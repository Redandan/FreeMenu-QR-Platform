package com.freemenu.controller;

import com.freemenu.dto.LoginRequest;
import com.freemenu.dto.LoginResponse;
import com.freemenu.dto.MerchantDTO;
import com.freemenu.entity.Merchant;
import com.freemenu.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "認證 API", description = "商家註冊和登入相關 API")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "商家註冊", description = "註冊新的商家帳號")
    public ResponseEntity<Merchant> register(@Valid @RequestBody MerchantDTO dto) {
        Merchant merchant = authService.register(dto);
        return ResponseEntity.ok(merchant);
    }

    @PostMapping("/login")
    @Operation(summary = "商家登入", description = "登入獲取 JWT Token")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}
