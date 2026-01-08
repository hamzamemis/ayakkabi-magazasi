package com.eticaret.ayakkabi_magazasi.config;

import com.eticaret.ayakkabi_magazasi.entity.User;
import com.eticaret.ayakkabi_magazasi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.password:admin123}")
    private String adminPassword;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        //
        userRepository.findByUsername(adminUsername).ifPresentOrElse(
                admin -> {

                    admin.setPassword(passwordEncoder.encode(adminPassword));
                    admin.setEnabled(true);
                    userRepository.save(admin);
                    System.out.println("🔄 Mevcut Admin şifresi ve durumu güncellendi.");
                },
                () -> {

                    User admin = new User();
                    admin.setUsername(adminUsername);
                    admin.setPassword(passwordEncoder.encode(adminPassword));
                    admin.setRole("ROLE_ADMIN");
                    admin.setAddress("Sistem Yönetim Merkezi");
                    admin.setPhone("00000000000");
                    admin.setEnabled(true);
                    userRepository.save(admin);
                    System.out.println("✅ Sistem ilk kez başlatıldı: Admin hesabı oluşturuldu.");
                }
        );
    }
}