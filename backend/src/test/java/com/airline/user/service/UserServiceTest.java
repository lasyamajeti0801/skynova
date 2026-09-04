package com.airline.user.service;

import com.airline.audit.service.AuditService;
import com.airline.common.enums.RoleType;
import com.airline.common.enums.UserStatus;
import com.airline.exception.ConflictException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.user.dto.UserManagementDto;
import com.airline.user.dto.UserProfileDto;
import com.airline.user.entity.Role;
import com.airline.user.entity.User;
import com.airline.user.repository.LoginHistoryRepository;
import com.airline.user.repository.RoleRepository;
import com.airline.user.repository.UserRepository;
import com.airline.user.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private LoginHistoryRepository loginHistoryRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuditService auditService;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(
                userRepository,
                roleRepository,
                loginHistoryRepository,
                passwordEncoder,
                auditService
        );
    }

    @Test
    @DisplayName("Should return user profile when email exists")
    void testGetCurrentUserProfile_Success() {
        User user = new User("pilot@skyflow.com", "hashed_pwd", "John", "Doe", "+1-555-1234");
        user.setId(10L);
        user.getRoles().add(new Role(RoleType.ROLE_FLIGHT_OPS_MANAGER, "Ops Manager"));

        when(userRepository.findByEmail("pilot@skyflow.com")).thenReturn(Optional.of(user));

        UserProfileDto profile = userService.getCurrentUserProfile("pilot@skyflow.com");

        assertNotNull(profile);
        assertEquals("pilot@skyflow.com", profile.getEmail());
        assertEquals("John", profile.getFirstName());
        assertEquals("Doe", profile.getLastName());
        assertEquals(1, profile.getRoles().size());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user email does not exist")
    void testGetCurrentUserProfile_NotFound() {
        when(userRepository.findByEmail("unknown@skyflow.com")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                userService.getCurrentUserProfile("unknown@skyflow.com"));
    }

    @Test
    @DisplayName("Should throw ConflictException when creating user with duplicate email")
    void testCreateUserByAdmin_DuplicateEmail() {
        UserManagementDto dto = new UserManagementDto(
                "existing@skyflow.com", "Secret@123", "Jane", "Smith",
                "+1-555-9876", UserStatus.ACTIVE, Set.of(RoleType.ROLE_AIRPORT_ADMIN)
        );

        when(userRepository.existsByEmail("existing@skyflow.com")).thenReturn(true);

        assertThrows(ConflictException.class, () -> userService.createUserByAdmin(dto));
    }

    @Test
    @DisplayName("Should successfully provision user and encode raw password")
    void testCreateUserByAdmin_Success() {
        UserManagementDto dto = new UserManagementDto(
                "newstaff@skyflow.com", "Password@123", "Alice", "Brown",
                "+1-555-2233", UserStatus.ACTIVE, Set.of(RoleType.ROLE_CHECKIN_STAFF)
        );

        Role checkinRole = new Role(RoleType.ROLE_CHECKIN_STAFF, "Check-in Staff");

        when(userRepository.existsByEmail("newstaff@skyflow.com")).thenReturn(false);
        when(passwordEncoder.encode("Password@123")).thenReturn("encoded_pass");
        when(roleRepository.findByName(RoleType.ROLE_CHECKIN_STAFF)).thenReturn(Optional.of(checkinRole));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(99L);
            return u;
        });

        UserProfileDto result = userService.createUserByAdmin(dto);

        assertNotNull(result);
        assertEquals("newstaff@skyflow.com", result.getEmail());
        assertEquals(99L, result.getId());
        verify(passwordEncoder).encode("Password@123");
        verify(userRepository).save(any(User.class));
    }
}
