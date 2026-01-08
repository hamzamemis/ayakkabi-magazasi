package com.eticaret.ayakkabi_magazasi.repository;

import com.eticaret.ayakkabi_magazasi.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // FETCH komutu; Sipariş, Müşteri ve Ürün bilgilerini tek pakette getirir
    @Query("SELECT oi FROM OrderItem oi " +
            "JOIN FETCH oi.order o " +
            "JOIN FETCH o.user u " +
            "JOIN FETCH oi.product p " +
            "WHERE p.seller.id = :sellerId")
    List<OrderItem> findByProductSellerId(@Param("sellerId") Long sellerId);
}