package com.freemenu.service;

import com.freemenu.dto.LoginRequest;
import com.freemenu.dto.LoginResponse;
import com.freemenu.dto.MerchantDTO;
import com.freemenu.entity.Merchant;
import com.freemenu.repository.MerchantRepository;
import com.freemenu.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final MerchantRepository merchantRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public Merchant register(MerchantDTO dto) {
        if (merchantRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email 已被註冊");
        }

        Merchant merchant = new Merchant();
        merchant.setEmail(dto.getEmail());
        merchant.setPassword(passwordEncoder.encode(dto.getPassword()));
        merchant.setName(dto.getName());
        merchant.setPhone(dto.getPhone());
        merchant.setStatus(Merchant.MerchantStatus.ACTIVE);

        return merchantRepository.save(merchant);
    }

    public LoginResponse login(LoginRequest request) {
        Merchant merchant = merchantRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Email 或密碼錯誤"));

        if (!passwordEncoder.matches(request.getPassword(), merchant.getPassword())) {
            throw new RuntimeException("Email 或密碼錯誤");
        }

        if (merchant.getStatus() != Merchant.MerchantStatus.ACTIVE) {
            throw new RuntimeException("帳號已被停用");
        }

        String token = jwtUtil.generateToken(merchant.getEmail(), merchant.getId());

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setEmail(merchant.getEmail());
        response.setName(merchant.getName());
        response.setMerchantId(merchant.getId());

        return response;
    }
}
