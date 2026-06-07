package com.ricefinance.backend.user;

import com.ricefinance.backend.auth.CurrentUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class MeController {
    @GetMapping("/me")
    UserDto me(@CurrentUser User user) {
        return UserDto.from(user);
    }
}
