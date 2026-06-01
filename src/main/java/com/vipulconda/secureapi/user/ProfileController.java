package com.vipulconda.secureapi.user;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vipulconda.secureapi.auth.UserPrincipal;
import com.vipulconda.secureapi.user.dto.UserResponse;

@RestController
@RequestMapping("/api/me")
public class ProfileController {

    @GetMapping("/profile")
    public UserResponse profile(@AuthenticationPrincipal UserPrincipal principal) {
        return UserResponse.from(principal.getUser());
    }
}
