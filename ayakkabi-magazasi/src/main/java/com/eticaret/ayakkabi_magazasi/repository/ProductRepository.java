package com.eticaret.ayakkabi_magazasi.repository;

import com.eticaret.ayakkabi_magazasi.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByActiveTrue();

    // Cinsiyet filtrelemesi için
    List<Product> findByGenderAndActiveTrue(String gender);

    // Arama çubuğu için
    List<Product> findByNameContainingIgnoreCaseAndActiveTrue(String name);

    List<Product> findBySellerIdAndActiveTrue(Long sellerId);
    // Sadece hem AKTİF hem de ONAYLANMIŞ ürünleri getirir
    List<Product> findByActiveTrueAndStatus(String status);
}