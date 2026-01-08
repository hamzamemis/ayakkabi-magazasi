package com.eticaret.ayakkabi_magazasi.config;

import com.eticaret.ayakkabi_magazasi.service.MyUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final MyUserDetailsService userDetailsService;

    public SecurityConfig(MyUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authenticationProvider(authenticationProvider())
                .authorizeHttpRequests(auth -> auth
                        // 1. HERKESE AÇIK ALANLAR: index.html ve ürün listeleme API'si buraya eklendi
                        .requestMatchers("/", "/index.html", "/register.html", "/login.html", "/auth/**", "/css/**", "/js/**", "/api/products/all").permitAll()

                        // 2. YÖNETİCİ ALANLARI
                        .requestMatchers("/admin.html", "/admin/**").hasRole("ADMIN")

                        // 3. SATICI ALANLARI
                        .requestMatchers("/seller.html", "/seller/**").hasRole("SELLER")

                        .anyRequest().authenticated()
                )
                .formLogin(login -> login
                        .loginPage("/login.html")
                        .loginProcessingUrl("/login")
                        .successHandler((request, response, authentication) -> {
                            var roles = authentication.getAuthorities();
                            String redirectUrl = "/index.html";
                            for (var role : roles) {
                                if (role.getAuthority().equals("ROLE_ADMIN")) {
                                    redirectUrl = "/admin.html";
                                    break;
                                } else if (role.getAuthority().equals("ROLE_SELLER")) {
                                    redirectUrl = "/seller.html";
                                    break;
                                }
                            }
                            response.sendRedirect(redirectUrl);
                        })
                        .failureUrl("/login.html?error=true")
                        .permitAll()
                )
                .logout(logout -> logout.logoutSuccessUrl("/login.html?logout=true").permitAll());

        return http.build();
    }
}