package com.eticaret.ayakkabi_magazasi.repository;

import com.eticaret.ayakkabi_magazasi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    // 1. Kullanıcıları kayıt sırasına (ID'ye) göre sıralar
    List<User> findAllByOrderByIdAsc();


}