package hu.offlimits.controller;

import hu.offlimits.dto.request.ChangePasswordRequest;
import hu.offlimits.dto.request.LoginRequest;
import hu.offlimits.dto.request.RegisterRequest;
import hu.offlimits.dto.request.UpdateProfileRequest;
import hu.offlimits.dto.response.AuthResponse;
import hu.offlimits.dto.response.OkResponse;
import hu.offlimits.dto.response.UserResponse;
import hu.offlimits.security.SecurityUtils;
import hu.offlimits.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest r) {
        return service.register(r);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest r) {
        return service.login(r);
    }

    @GetMapping("/me")
    public UserResponse me(HttpServletRequest req) {
        return service.me(SecurityUtils.require(req));
    }

    @PutMapping("/profile")
    public UserResponse profile(HttpServletRequest req, @RequestBody UpdateProfileRequest r) {
        return service.updateProfile(SecurityUtils.require(req), r);
    }

    @PostMapping("/change-password")
    public OkResponse changePassword(HttpServletRequest req, @RequestBody ChangePasswordRequest r) {
        service.changePassword(SecurityUtils.require(req), r);
        return OkResponse.yes();
    }
}
