package com.eticaret.ayakkabi_magazasi.repository;

import com.eticaret.ayakkabi_magazasi.entity.Cart;
import com.eticaret.ayakkabi_magazasi.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    // Ürün silindiğinde sepetteki karşılıklarını da silmek için gereken metot
    @Transactional
    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.product.id = :productId")
    void deleteByProductId(Long productId);

    // Sipariş tamamlandığında tüm sepeti boşaltmak için gereken metot
    @Transactional
    void deleteAllByCart(Cart cart);
}