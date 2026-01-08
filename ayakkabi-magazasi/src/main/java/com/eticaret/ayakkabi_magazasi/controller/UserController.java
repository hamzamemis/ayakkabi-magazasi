package com.eticaret.ayakkabi_magazasi.controller;

import com.eticaret.ayakkabi_magazasi.entity.User;
import com.eticaret.ayakkabi_magazasi.repository.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/me")
    public Map<String, String> getMyInfo(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        Map<String, String> info = new HashMap<>();
        info.put("username", user.getUsername());
        info.put("role", user.getRole());
        info.put("address", user.getAddress() != null ? user.getAddress() : "");
        info.put("phone", user.getPhone() != null ? user.getPhone() : "");
        info.put("businessName", user.getBusinessName() != null ? user.getBusinessName() : "");
        return info;
    }

    // Ortak Şifre Güncelleme
    @PostMapping("/update-password")
    public String updatePassword(@RequestParam String newPassword, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return "Şifreniz başarıyla güncellendi.";
    }

    // Müşteri/Satıcı Bilgi Güncelleme
    @PostMapping("/update-info")
    public String updateInfo(@RequestParam String address,
                             @RequestParam String phone,
                             @RequestParam(required = false) String businessName,
                             @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        user.setAddress(address);
        user.setPhone(phone);
        if(businessName != null) user.setBusinessName(businessName);
        userRepository.save(user);
        return "Bilgiler başarıyla güncellendi.";
    }
}