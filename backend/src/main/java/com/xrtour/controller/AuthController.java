package com.xrtour.controller;

import com.xrtour.common.Result;
import com.xrtour.dto.LoginRequest;
import com.xrtour.dto.ProfileUpdateRequest;
import com.xrtour.dto.RegisterRequest;
import com.xrtour.service.AuthService;
import com.xrtour.service.UploadService;
import com.xrtour.vo.LoginVO;
import com.xrtour.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UploadService uploadService;

    public AuthController(AuthService authService, UploadService uploadService) {
        this.authService = authService;
        this.uploadService = uploadService;
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(authService.login(request));
    }

    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterRequest request) {
        return Result.ok(authService.register(request));
    }

    @GetMapping("/current")
    public Result<UserVO> current() {
        return Result.ok(authService.current());
    }

    @PostMapping("/profile")
    public Result<LoginVO> updateProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        return Result.ok(authService.updateProfile(request));
    }

    @PostMapping("/avatar")
    public Result<String> avatar(@RequestParam("file") MultipartFile file) {
        return Result.ok(uploadService.uploadImage(file));
    }

    @PostMapping("/upload/release")
    public Result<Void> releaseUpload(@RequestBody List<String> urls) {
        uploadService.releaseTemp(urls);
        return Result.ok();
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.ok();
    }
}
