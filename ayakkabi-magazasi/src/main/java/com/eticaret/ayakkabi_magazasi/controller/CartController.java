package com.eticaret.ayakkabi_magazasi.controller;

import com.eticaret.ayakkabi_magazasi.entity.*;
import com.eticaret.ayakkabi_magazasi.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartController(CartItemRepository cartItemRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // 1. Ürünü Sepete Ekle (Numara ve Stok Kontrollü)
    @PostMapping("/add/{productId}")
    public String addToCart(@PathVariable Long productId, @RequestParam Integer size, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        Product product = productRepository.findById(productId).orElseThrow();

        // Stok kontrolü
        Integer currentStock = product.getSizeStocks().get(size);
        if(currentStock == null || currentStock <= 0) return "Hata: Seçilen numara stokta yok!";

        Cart cart = user.getCart();
        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId) && i.getSelectedSize().equals(size))
                .findFirst().orElse(null);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + 1);
            cartItemRepository.save(existing);
        } else {
            CartItem newItem = new CartItem();
            newItem.setProduct(product);
            newItem.setCart(cart);
            newItem.setQuantity(1);
            newItem.setSelectedSize(size);
            cartItemRepository.save(newItem);
        }
        return "Ürün (" + size + " Numara) sepete eklendi.";
    }

    // 2. Sepet İçeriğini Listele
    @GetMapping("/items")
    public List<CartItem> getCartItems(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        return user.getCart().getItems();
    }

    // 3.  Sepetten Ürün Kaldır
    @DeleteMapping("/remove/{itemId}")
    @Transactional
    public ResponseEntity<String> removeFromCart(@PathVariable Long itemId) {
        try {

            cartItemRepository.deleteById(itemId);
            return ResponseEntity.ok("Ürün sepetten kaldırıldı.");
        } catch (Exception e) {

            return ResponseEntity.status(500).body("Hata: Ürün kaldırılırken bir sunucu hatası oluştu.");
        }
    }
}