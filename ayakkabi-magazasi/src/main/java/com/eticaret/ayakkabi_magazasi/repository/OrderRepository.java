package com.eticaret.ayakkabi_magazasi.repository;

import com.eticaret.ayakkabi_magazasi.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    long countByUserIdAndStatusNot(Long userId, String status);
    // Kullanıcının siparişlerini tarihe göre tersten listeler
    List<Order> findByUserIdOrderByOrderDateDesc(Long userId);
}