package com.eticaret.ayakkabi_magazasi.service;

import com.eticaret.ayakkabi_magazasi.entity.Cart;
import com.eticaret.ayakkabi_magazasi.entity.User;
import com.eticaret.ayakkabi_magazasi.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void register(String username, String password, String role) {
        if(userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Kullanıcı zaten mevcut!");
        }

        User user = new User();
        user.setUsername(username);

        //  ŞİFRELEME: BCrypt ile güvenli hale getiriyoruz
        user.setPassword(passwordEncoder.encode(password));


        String formattedRole = role.toUpperCase();
        if (!formattedRole.startsWith("ROLE_")) {
            formattedRole = "ROLE_" + formattedRole;
        }
        user.setRole(formattedRole);

        //  SEPET ATAMASI
        Cart cart = new Cart();
        cart.setUser(user);
        user.setCart(cart);

        userRepository.save(user);
        System.out.println("✅ Yeni kullanıcı başarıyla kaydedildi: " + username + " (" + formattedRole + ")");
    }
}