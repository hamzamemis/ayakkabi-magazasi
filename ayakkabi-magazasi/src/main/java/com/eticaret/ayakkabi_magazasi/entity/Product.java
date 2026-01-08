package com.eticaret.ayakkabi_magazasi.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 500)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Double price;

    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl;

    private String gender;

    //  Yeni eklenen ürünler admin onaylayana kadar pasif kalır
    private boolean active = false;

    // Onay Sistemi için Durum Alanı
    // Varsayılan değer: PENDING (Beklemede). Diğer değerler: APPROVED (Onaylandı)
    @Column(nullable = false)
    private String status = "PENDING";

    @ElementCollection
    @CollectionTable(name = "product_size_stocks", joinColumns = @JoinColumn(name = "product_id"))
    @MapKeyColumn(name = "shoe_size")
    @Column(name = "stock_count")
    private Map<Integer, Integer> sizeStocks = new HashMap<>();

    @ManyToOne
    @JoinColumn(name = "seller_id")
    @JsonIgnoreProperties({"password", "cart", "orders", "role", "address", "phone"})
    private User seller;
}