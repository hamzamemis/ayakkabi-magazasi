package com.eticaret.ayakkabi_magazasi.controller;

import com.eticaret.ayakkabi_magazasi.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public String register(@RequestParam String username, @RequestParam String password, @RequestParam String role) {
        try {
            authService.register(username, password, role);
            return "Kayıt başarılı! Şimdi giriş yapabilirsiniz.";
        } catch (Exception e) {
            return "Hata: " + e.getMessage();
        }
    }
}