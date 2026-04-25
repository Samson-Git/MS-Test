package com.ms.backend.api.mapper;

import com.ms.backend.api.dto.UserDto;
import com.ms.backend.domain.user.User;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between User entity and UserDto.
 * Follows Single Responsibility Principle by separating data transformation logic.
 */
@Component
public class UserMapper {

    /**
     * Converts User entity to UserDto.
     * Only includes non-sensitive information.
     */
    public UserDto toDto(User user) {
        if (user == null) {
            return null;
        }

        return UserDto.builder()
            .userId(user.getUserId())
            .name(user.getName())
            .build();
    }

    /**
     * Creates a User entity from a registration/update request.
     * Note: Password is not set here - it should be set by the service layer.
     */
    public User toEntity(UserDto dto) {
        if (dto == null) {
            return null;
        }

        User user = new User();
        user.setUserId(dto.getUserId());
        user.setName(dto.getName());
        return user;
    }
}
