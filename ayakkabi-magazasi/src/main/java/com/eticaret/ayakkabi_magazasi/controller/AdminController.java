package com.eticaret.ayakkabi_magazasi.controller;

import com.eticaret.ayakkabi_magazasi.entity.Order;
import com.eticaret.ayakkabi_magazasi.entity.Product;
import com.eticaret.ayakkabi_magazasi.entity.User;
import com.eticaret.ayakkabi_magazasi.repository.OrderRepository;
import com.eticaret.ayakkabi_magazasi.repository.ProductRepository;
import com.eticaret.ayakkabi_magazasi.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public AdminController(UserRepository userRepository,
                           ProductRepository productRepository,
                           OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    // ==========================================
    // 📊 ÖZELLİK 1: DASHBOARD İSTATİSTİKLERİ
    // ==========================================
    @GetMapping("/stats")
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        double totalRevenue = orderRepository.findAll().stream()
                .mapToDouble(Order::getTotalAmount)
                .sum();


        List<User> allUsers = userRepository.findAllByOrderByIdAsc();

        stats.put("totalRevenue", totalRevenue);
        stats.put("orderCount", orderRepository.count());
        stats.put("customerCount", allUsers.stream().filter(u -> "ROLE_CUSTOMER".equals(u.getRole())).count());
        stats.put("sellerCount", allUsers.stream().filter(u -> "ROLE_SELLER".equals(u.getRole())).count());

        return stats;
    }

    // ==========================================
    // 🛡️ ÖZELLİK 2: ÜRÜN ONAY SİSTEMİ
    // ==========================================
    @GetMapping("/pending-products")
    public List<Product> getPendingProducts() {
        return productRepository.findAll().stream()
                .filter(p -> "PENDING".equals(p.getStatus()))
                .toList();
    }

    @PostMapping("/approve-product/{id}")
    public ResponseEntity<String> approveProduct(@PathVariable Long id) {
        Product product = productRepository.findById(id).orElseThrow();
        product.setStatus("APPROVED");
        product.setActive(true);
        productRepository.save(product);
        return ResponseEntity.ok("Ürün başarıyla onaylandı ve satışa sunuldu.");
    }

    // ==========================================
    // ❄️ ÖZELLİK 3: KULLANICI YÖNETİMİ & DONDURMA
    // ==========================================
    @GetMapping("/users")
    public List<User> getAllUsers() {
        // KRİTİK DEĞİŞİKLİK: Artık kullanıcılar her zaman ID sırasına göre gelir
        return userRepository.findAllByOrderByIdAsc();
    }

    @PostMapping("/toggle-user/{id}")
    public ResponseEntity<String> toggleUserStatus(@PathVariable Long id) {
        User user = userRepository.findById(id).orElseThrow();

        if ("admin".equals(user.getUsername())) {
            return ResponseEntity.badRequest().body("Admin hesabı dondurulamaz!");
        }

        user.setEnabled(!user.isEnabled());
        userRepository.save(user);

        String message = user.isEnabled() ? "Hesap aktif edildi." : "Hesap donduruldu.";
        return ResponseEntity.ok(message);
    }

    @DeleteMapping("/delete-user/{id}")
    public void deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
    }
}