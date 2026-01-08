package com.eticaret.ayakkabi_magazasi.controller;

import com.eticaret.ayakkabi_magazasi.entity.*;
import com.eticaret.ayakkabi_magazasi.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ReviewController(ReviewRepository reviewRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // 1. Yorum Ekleme
    @PostMapping("/add")
    public ResponseEntity<?> addReview(@RequestBody Map<String, Object> payload, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long productId = Long.valueOf(payload.get("productId").toString());
            String comment = payload.get("comment").toString();
            int rating = (int) payload.get("rating");

            User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
            Product product = productRepository.findById(productId).orElseThrow();

            Review review = new Review();
            review.setUser(user);
            review.setProduct(product);
            review.setComment(comment);
            review.setRating(rating);
            review.setCreatedAt(LocalDateTime.now());

            reviewRepository.save(review);
            return ResponseEntity.ok("Yorum başarıyla eklendi.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Hata: " + e.getMessage());
        }
    }

    // 2. Ürüne Ait Yorumları Listeleme
    @GetMapping("/product/{productId}")
    public List<Review> getProductReviews(@PathVariable Long productId) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
    }
}