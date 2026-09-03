package com.airline.user.service.impl;

import com.airline.audit.service.AuditService;
import com.airline.common.enums.RoleType;
import com.airline.common.enums.UserStatus;
import com.airline.exception.ConflictException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.exception.TokenRefreshException;
import com.airline.exception.UnauthorizedException;
import com.airline.security.jwt.JwtTokenProvider;
import com.airline.security.user.UserPrincipal;
import com.airline.user.dto.JwtAuthResponse;
import com.airline.user.dto.LoginRequest;
import com.airline.user.dto.PasswordChangeRequest;
import com.airline.user.dto.RegisterRequest;
import com.airline.user.dto.TokenRefreshRequest;
import com.airline.user.entity.LoginHistory;
import com.airline.user.entity.RefreshToken;
import com.airline.user.entity.Role;
import com.airline.user.entity.User;
import com.airline.user.repository.LoginHistoryRepository;
import com.airline.user.repository.RefreshTokenRepository;
import com.airline.user.repository.RoleRepository;
import com.airline.user.repository.UserRepository;
import com.airline.user.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of AuthService handling secure authentication, JWT lifecycle, and brute-force protection.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final LoginHistoryRepository loginHistoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuditService auditService;

    @Value("${app.jwt.refresh-token-expiration-ms:604800000}")
    private long refreshTokenDurationMs;

    @Value("${app.security.max-failed-login-attempts:5}")
    private int maxFailedAttempts;

    @Value("${app.security.lockout-duration-minutes:15}")
    private int lockoutDurationMinutes;

    public AuthServiceImpl(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            LoginHistoryRepository loginHistoryRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider tokenProvider,
            AuditService auditService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.loginHistoryRepository = loginHistoryRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public JwtAuthResponse register(RegisterRequest request, HttpServletRequest httpRequest) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("An account with email " + request.getEmail() + " already exists");
        }

        User user = new User(
                request.getEmail().toLowerCase().trim(),
                passwordEncoder.encode(request.getPassword()),
                request.getFirstName().trim(),
                request.getLastName().trim(),
                request.getPhone()
        );

        Role customerRole = roleRepository.findByName(RoleType.ROLE_CUSTOMER)
                .orElseGet(() -> roleRepository.save(new Role(RoleType.ROLE_CUSTOMER, "Registered Customer / Traveler")));
        user.getRoles().add(customerRole);

        User savedUser = userRepository.save(user);

        String ipAddress = extractClientIp(httpRequest);
        String userAgent = httpRequest != null ? httpRequest.getHeader("User-Agent") : "Unknown";

        auditService.logAction(
                savedUser,
                "REGISTER",
                "User",
                savedUser.getId().toString(),
                null,
                "User registered with ROLE_CUSTOMER",
                ipAddress,
                userAgent
        );

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String accessToken = tokenProvider.generateToken(authentication);
        RefreshToken refreshToken = createRefreshToken(savedUser);

        List<String> roles = savedUser.getRoles().stream()
                .map(r -> r.getName().name())
                .toList();

        return new JwtAuthResponse(
                accessToken,
                refreshToken.getToken(),
                tokenProvider.getExpirationMs(),
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                roles
        );
    }

    @Override
    @Transactional
    public JwtAuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        String email = request.getEmail().toLowerCase().trim();
        String ipAddress = extractClientIp(httpRequest);
        String userAgent = httpRequest != null ? httpRequest.getHeader("User-Agent") : "Unknown";

        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isPresent()) {
            User user = userOptional.get();

            if (!user.isAccountNonLocked()) {
                loginHistoryRepository.save(new LoginHistory(user, ipAddress, userAgent, "LOCKED", "Account temporarily locked"));
                throw new LockedException("Your account is locked due to multiple failed login attempts. Please try again later.");
            }

            try {
                Authentication authentication = authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(email, request.getPassword())
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);

                user.setFailedAttempts(0);
                user.setLockedUntil(null);
                user.setLastLoginAt(Instant.now());
                userRepository.save(user);

                loginHistoryRepository.save(new LoginHistory(user, ipAddress, userAgent, "SUCCESS", null));

                String accessToken = tokenProvider.generateToken(authentication);
                RefreshToken refreshToken = createRefreshToken(user);

                UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
                List<String> roles = principal.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .filter(a -> a.startsWith("ROLE_"))
                        .toList();

                return new JwtAuthResponse(
                        accessToken,
                        refreshToken.getToken(),
                        tokenProvider.getExpirationMs(),
                        user.getId(),
                        user.getEmail(),
                        user.getFirstName(),
                        user.getLastName(),
                        roles
                );
            } catch (BadCredentialsException ex) {
                int attempts = user.getFailedAttempts() + 1;
                user.setFailedAttempts(attempts);
                if (attempts >= maxFailedAttempts) {
                    user.setLockedUntil(Instant.now().plus(lockoutDurationMinutes, ChronoUnit.MINUTES));
                }
                userRepository.save(user);
                loginHistoryRepository.save(new LoginHistory(user, ipAddress, userAgent, "FAILED", "Invalid password"));
                throw ex;
            }
        } else {
            loginHistoryRepository.save(new LoginHistory(null, ipAddress, userAgent, "FAILED", "User not found"));
            throw new BadCredentialsException("Invalid email or password");
        }
    }

    @Override
    @Transactional
    public JwtAuthResponse refreshToken(TokenRefreshRequest request) {
        String requestToken = request.getRefreshToken();

        RefreshToken refreshToken = refreshTokenRepository.findByToken(requestToken)
                .orElseThrow(() -> new TokenRefreshException(requestToken, "Refresh token not found in system"));

        if (refreshToken.isRevoked() || refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            throw new TokenRefreshException(requestToken, "Refresh token has expired or was revoked. Please sign in again.");
        }

        User user = refreshToken.getUser();
        if (user.getStatus() != UserStatus.ACTIVE || !user.isAccountNonLocked()) {
            throw new TokenRefreshException(requestToken, "User account is suspended or locked");
        }

        List<String> roles = user.getRoles().stream()
                .map(r -> r.getName().name())
                .toList();

        String newAccessToken = tokenProvider.generateTokenFromEmail(user.getEmail(), user.getId(), roles);

        // Rotate refresh token for replay attack mitigation
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(Instant.now().plus(refreshTokenDurationMs, ChronoUnit.MILLIS));
        refreshTokenRepository.save(refreshToken);

        return new JwtAuthResponse(
                newAccessToken,
                refreshToken.getToken(),
                tokenProvider.getExpirationMs(),
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                roles
        );
    }

    @Override
    @Transactional
    public void logout(String email) {
        userRepository.findByEmail(email).ifPresent(refreshTokenRepository::deleteByUser);
    }

    @Override
    @Transactional
    public void changePassword(String email, PasswordChangeRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Current password provided does not match");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Invalidate existing sessions on password change
        refreshTokenRepository.deleteByUser(user);
    }

    private RefreshToken createRefreshToken(User user) {
        refreshTokenRepository.deleteByUser(user);

        RefreshToken refreshToken = new RefreshToken(
                user,
                UUID.randomUUID().toString(),
                Instant.now().plus(refreshTokenDurationMs, ChronoUnit.MILLIS)
        );

        return refreshTokenRepository.save(refreshToken);
    }

    private String extractClientIp(HttpServletRequest request) {
        if (request == null) {
            return "127.0.0.1";
        }
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null || xfHeader.isEmpty()) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }
}
