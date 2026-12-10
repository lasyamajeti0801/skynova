package com.airline.user.service;

import com.airline.common.dto.PageResponse;
import com.airline.common.enums.UserStatus;
import com.airline.user.dto.UserManagementDto;
import com.airline.user.dto.UserProfileDto;
import com.airline.user.entity.LoginHistory;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for user profile queries and administrative user lifecycle operations.
 */
public interface UserService {

    UserProfileDto getCurrentUserProfile(String email);

    UserProfileDto updateUserProfile(String email, UserProfileDto dto);

    PageResponse<UserProfileDto> getAllUsers(Pageable pageable);

    PageResponse<UserProfileDto> searchUsers(String query, Pageable pageable);

    UserProfileDto createUserByAdmin(UserManagementDto dto);

    UserProfileDto updateUserByAdmin(Long id, UserManagementDto dto);

    void toggleUserStatus(Long id, UserStatus status);

    PageResponse<LoginHistory> getUserLoginHistory(Long userId, Pageable pageable);
}
