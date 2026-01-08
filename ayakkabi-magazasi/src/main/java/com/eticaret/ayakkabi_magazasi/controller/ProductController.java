package com.eticaret.ayakkabi_magazasi.controller;

import com.eticaret.ayakkabi_magazasi.entity.*;
import com.eticaret.ayakkabi_magazasi.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@Controller
public class ProductController {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderItemRepository orderItemRepository;

    public ProductController(ProductRepository productRepository, UserRepository userRepository,
                             CartItemRepository cartItemRepository, OrderItemRepository orderItemRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderItemRepository = orderItemRepository;
    }

    // ==========================================
    // 1. KAMUYA (MÜŞTERİYE) AÇIK YOLLAR
    // ==========================================

    @GetMapping("/api/products/all")
    @ResponseBody
    public List<Product> getAllProducts() {
        // Sadece onaylı ürünleri müşteriye göster
        return productRepository.findByActiveTrueAndStatus("APPROVED");
    }

    @GetMapping("/api/products/search")
    @ResponseBody
    public List<Product> searchProducts(@RequestParam(required = false) String query,
                                        @RequestParam(required = false) String gender) {
        if (gender != null && !gender.isEmpty() && !gender.equals("TÜMÜ")) {
            return productRepository.findByGenderAndActiveTrue(gender);
        }
        if (query != null && !query.isEmpty()) {
            return productRepository.findByNameContainingIgnoreCaseAndActiveTrue(query);
        }
        return productRepository.findByActiveTrue();
    }

    @GetMapping("/api/products/{id}")
    @ResponseBody
    public Product getProduct(@PathVariable Long id) {
        return productRepository.findById(id).orElseThrow();
    }

    // ==========================================
    // 2. SATICIYA ÖZEL YOLLAR
    // ==========================================


    @GetMapping("/seller/orders")
    @ResponseBody
    public List<OrderItem> getIncomingOrders(@AuthenticationPrincipal UserDetails userDetails) {
        User seller = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        return orderItemRepository.findByProductSellerId(seller.getId());
    }

    @GetMapping("/seller/stats")
    @ResponseBody
    public Map<String, Object> getStats(@AuthenticationPrincipal UserDetails userDetails) {
        User seller = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        List<OrderItem> sales = orderItemRepository.findByProductSellerId(seller.getId());
        double rev = 0; int sold = 0;
        for (OrderItem i : sales) {
            rev += (i.getPriceAtPurchase() * i.getQuantity());
            sold += i.getQuantity();
        }
        Map<String, Object> stats = new HashMap<>();
        stats.put("revenue", rev);
        stats.put("soldCount", sold);
        return stats;
    }

    @PostMapping("/seller/update/{id}")
    public String updateProduct(@PathVariable Long id, @RequestParam String name,
                                @RequestParam String description, @RequestParam Double price,
                                @RequestParam String gender, @RequestParam Map<String, String> allParams,
                                @RequestParam(required = false) String imageUrl,
                                @AuthenticationPrincipal UserDetails userDetails) {
        User seller = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        Product product = productRepository.findById(id).orElseThrow();
        if (product.getSeller().getId().equals(seller.getId())) {
            product.setName(name);
            product.setDescription(description);
            product.setPrice(price);
            product.setGender(gender);
            if(imageUrl != null && !imageUrl.isEmpty()) product.setImageUrl(imageUrl);

            Map<Integer, Integer> sizeStocks = new HashMap<>();
            List<Integer> sizes = gender.equals("KADIN") ? Arrays.asList(35,36,37,38,39) : Arrays.asList(40,41,42,43,44);
            for(Integer s : sizes) {
                String val = allParams.get("stock_" + s);
                sizeStocks.put(s, (val != null && !val.isEmpty()) ? Integer.parseInt(val) : 0);
            }
            product.setSizeStocks(sizeStocks);
            productRepository.save(product);
        }
        return "redirect:/seller.html?updated";
    }

    @PostMapping("/seller/add-product")
    public String addProduct(@RequestParam String name, @RequestParam String description,
                             @RequestParam Double price, @RequestParam String gender,
                             @RequestParam Map<String, String> allParams,
                             @RequestParam(required = false) String imageUrl,
                             @AuthenticationPrincipal UserDetails userDetails) {
        User seller = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setGender(gender);
        product.setSeller(seller);
        product.setActive(true);
        product.setImageUrl((imageUrl == null || imageUrl.isEmpty()) ? "https://via.placeholder.com/150" : imageUrl);

        Map<Integer, Integer> sizeStocks = new HashMap<>();
        List<Integer> expected = gender.equals("KADIN") ? Arrays.asList(35,36,37,38,39) : Arrays.asList(40,41,42,43,44);
        for(Integer s : expected) {
            String val = allParams.get("stock_" + s);
            sizeStocks.put(s, (val != null && !val.isEmpty()) ? Integer.parseInt(val) : 0);
        }
        product.setSizeStocks(sizeStocks);
        productRepository.save(product);
        return "redirect:/seller.html?success";
    }

    @GetMapping("/seller/my-products")
    @ResponseBody
    public List<Product> getMyProducts(@AuthenticationPrincipal UserDetails userDetails) {
        User seller = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        return productRepository.findBySellerIdAndActiveTrue(seller.getId());
    }

    @DeleteMapping("/seller/delete/{productId}")
    @ResponseBody
    public ResponseEntity<String> deleteProduct(@PathVariable Long productId, @AuthenticationPrincipal UserDetails userDetails) {
        User seller = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        Product product = productRepository.findById(productId).orElseThrow();
        if (product.getSeller().getId().equals(seller.getId())) {
            product.setActive(false);
            productRepository.save(product);
            cartItemRepository.deleteByProductId(productId);
            return ResponseEntity.ok("Silindi");
        }
        return ResponseEntity.status(403).build();
    }
}