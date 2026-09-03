package com.airline.user.service.impl;

import com.airline.audit.service.AuditService;
import com.airline.common.dto.PageResponse;
import com.airline.common.enums.RoleType;
import com.airline.common.enums.UserStatus;
import com.airline.exception.ConflictException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.user.dto.UserManagementDto;
import com.airline.user.dto.UserProfileDto;
import com.airline.user.entity.LoginHistory;
import com.airline.user.entity.Role;
import com.airline.user.entity.User;
import com.airline.user.repository.LoginHistoryRepository;
import com.airline.user.repository.RoleRepository;
import com.airline.user.repository.UserRepository;
import com.airline.user.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Implementation of UserService managing profiles and role provisioning.
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final LoginHistoryRepository loginHistoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public UserServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            LoginHistoryRepository loginHistoryRepository,
            PasswordEncoder passwordEncoder,
            AuditService auditService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.loginHistoryRepository = loginHistoryRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileDto getCurrentUserProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return toProfileDto(user);
    }

    @Override
    @Transactional
    public UserProfileDto updateUserProfile(String email, UserProfileDto dto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        user.setFirstName(dto.getFirstName().trim());
        user.setLastName(dto.getLastName().trim());
        user.setPhone(dto.getPhone());

        User updatedUser = userRepository.save(user);

        auditService.logAction(
                updatedUser,
                "UPDATE_PROFILE",
                "User",
                updatedUser.getId().toString(),
                null,
                "Updated personal profile details",
                null,
                null
        );

        return toProfileDto(updatedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserProfileDto> getAllUsers(Pageable pageable) {
        Page<UserProfileDto> page = userRepository.findAll(pageable).map(this::toProfileDto);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserProfileDto> searchUsers(String query, Pageable pageable) {
        Page<UserProfileDto> page = userRepository.searchUsers(query, pageable).map(this::toProfileDto);
        return PageResponse.from(page);
    }

    @Override
    @Transactional
    public UserProfileDto createUserByAdmin(UserManagementDto dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("User with email " + dto.getEmail() + " already exists");
        }

        String rawPassword = dto.getPassword() != null && !dto.getPassword().isBlank()
                ? dto.getPassword() : "TempPass@123";

        User user = new User(
                dto.getEmail().toLowerCase().trim(),
                passwordEncoder.encode(rawPassword),
                dto.getFirstName().trim(),
                dto.getLastName().trim(),
                dto.getPhone()
        );
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : UserStatus.ACTIVE);

        Set<Role> roles = resolveRoles(dto.getRoles());
        user.setRoles(roles);

        User savedUser = userRepository.save(user);

        auditService.logAction(
                "CREATE_USER_ADMIN",
                "User",
                savedUser.getId().toString(),
                null,
                "User created with roles: " + dto.getRoles(),
                null,
                null
        );

        return toProfileDto(savedUser);
    }

    @Override
    @Transactional
    public UserProfileDto updateUserByAdmin(Long id, UserManagementDto dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        user.setFirstName(dto.getFirstName().trim());
        user.setLastName(dto.getLastName().trim());
        user.setPhone(dto.getPhone());
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }

        if (dto.getRoles() != null && !dto.getRoles().isEmpty()) {
            user.setRoles(resolveRoles(dto.getRoles()));
        }

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        }

        User updatedUser = userRepository.save(user);

        auditService.logAction(
                "UPDATE_USER_ADMIN",
                "User",
                updatedUser.getId().toString(),
                null,
                "User administrative attributes updated",
                null,
                null
        );

        return toProfileDto(updatedUser);
    }

    @Override
    @Transactional
    public void toggleUserStatus(Long id, UserStatus status) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        user.setStatus(status);
        userRepository.save(user);

        auditService.logAction(
                "CHANGE_USER_STATUS",
                "User",
                user.getId().toString(),
                null,
                "User status transitioned to " + status.name(),
                null,
                null
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoginHistory> getUserLoginHistory(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Page<LoginHistory> page = loginHistoryRepository.findByUserOrderByLoginTimestampDesc(user, pageable);
        return PageResponse.from(page);
    }

    private Set<Role> resolveRoles(Set<RoleType> roleTypes) {
        Set<Role> roles = new HashSet<>();
        if (roleTypes != null) {
            for (RoleType type : roleTypes) {
                Role role = roleRepository.findByName(type)
                        .orElseThrow(() -> new ResourceNotFoundException("Role", "name", type.name()));
                roles.add(role);
            }
        }
        return roles;
    }

    private UserProfileDto toProfileDto(User user) {
        List<String> roleNames = user.getRoles().stream()
                .map(r -> r.getName().name())
                .toList();

        return new UserProfileDto(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhone(),
                user.getStatus(),
                roleNames,
                user.getLastLoginAt(),
                user.getCreatedAt()
        );
    }
}
