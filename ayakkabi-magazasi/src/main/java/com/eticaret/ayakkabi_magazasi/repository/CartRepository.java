package com.eticaret.ayakkabi_magazasi.repository;

import com.eticaret.ayakkabi_magazasi.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, Long> {
}