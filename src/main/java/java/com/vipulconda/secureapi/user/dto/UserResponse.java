package com.vipulconda.secureapi.user.dto;

import com.vipulconda.secureapi.user.Role;
import com.vipulconda.secureapi.user.User;

public record UserResponse(Long id, String email, Role role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getRole());
    }
}
