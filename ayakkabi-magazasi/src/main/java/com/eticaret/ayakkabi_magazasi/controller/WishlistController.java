package com.eticaret.ayakkabi_magazasi.controller;

import com.eticaret.ayakkabi_magazasi.entity.*;
import com.eticaret.ayakkabi_magazasi.repository.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@RestController
@RequestMapping("/wishlist")
public class WishlistController {
    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public WishlistController(WishlistRepository wishlistRepository, UserRepository userRepository, ProductRepository productRepository) {
        this.wishlistRepository = wishlistRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @PostMapping("/toggle/{productId}")
    @Transactional
    public String toggleWishlist(@PathVariable Long productId, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        var existing = wishlistRepository.findByUserIdAndProductId(user.getId(), productId);

        if (existing.isPresent()) {
            wishlistRepository.delete(existing.get());
            return "Ürün favorilerden çıkarıldı.";
        } else {
            Product product = productRepository.findById(productId).orElseThrow();
            Wishlist w = new Wishlist();
            w.setUser(user);
            w.setProduct(product);
            wishlistRepository.save(w);
            return "Ürün favorilere eklendi.";
        }
    }

    @GetMapping("/my")
    public List<Wishlist> getMyWishlist(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        return wishlistRepository.findByUserId(user.getId());
    }
}