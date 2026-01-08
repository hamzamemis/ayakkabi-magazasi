package com.eticaret.ayakkabi_magazasi.controller;

import com.eticaret.ayakkabi_magazasi.entity.*;
import com.eticaret.ayakkabi_magazasi.repository.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public OrderController(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                           UserRepository userRepository, CartItemRepository cartItemRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.userRepository = userRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    /**
     * 1. Sipariş Verme İşlemi
     * Bu metod, kullanıcının adres ve telefon bilgilerini kontrol eder.
     * Bilgiler eksikse kullanıcıyı profil sayfasına yönlendirir.
     */
    @PostMapping("/place")
    @Transactional
    public String placeOrder(@AuthenticationPrincipal UserDetails userDetails) {
        // Giriş yapan kullanıcıyı veritabanından çek
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();

        // GÜVENLİK KONTROLÜ: Adres veya Telefon bilgisi eksik mi?
        if (user.getPhone() == null || user.getPhone().trim().isEmpty() ||
                user.getAddress() == null || user.getAddress().trim().isEmpty()) {
            // Kullanıcıyı uyarı ile profile yönlendir
            return "redirect:/profile.html?error=missing_info";
        }

        Cart cart = user.getCart();

        // Sepet boşsa hata ile geri gönder
        if (cart.getItems().isEmpty()) return "redirect:/cart.html?error=empty";

        // Yeni Sipariş Nesnesi Oluştur
        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("HAZIRLANIYOR");
        order.setTotalAmount(0.0);
        Order savedOrder = orderRepository.save(order);

        double total = 0;


        for (CartItem ci : new ArrayList<>(cart.getItems())) {
            Product p = ci.getProduct();
            total += (p.getPrice() * ci.getQuantity());

            OrderItem oi = new OrderItem();
            oi.setOrder(savedOrder);
            oi.setProduct(p);
            oi.setQuantity(ci.getQuantity());
            oi.setPriceAtPurchase(p.getPrice());
            oi.setSelectedSize(ci.getSelectedSize());
            orderItemRepository.save(oi);

            // STOK GÜNCELLEME: İlgili numaranın stoğunu düş
            if (p.getSizeStocks().containsKey(ci.getSelectedSize())) {
                int currentStock = p.getSizeStocks().get(ci.getSelectedSize());
                p.getSizeStocks().put(ci.getSelectedSize(), Math.max(0, currentStock - ci.getQuantity()));
                productRepository.save(p);
            }
        }

        // Sepeti temizle
        cartItemRepository.deleteAllByCart(cart);
        cart.getItems().clear();

        // Toplam tutarı kaydet ve siparişi tamamla
        savedOrder.setTotalAmount(total);
        orderRepository.save(savedOrder);

        return "redirect:/orders.html?success";
    }

    /**
     * 2. Müşterinin Kendi Siparişlerini Görmesi

     */
    @GetMapping("/my-orders")
    @ResponseBody
    public List<Order> getMyOrders(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        return orderRepository.findByUserIdOrderByOrderDateDesc(user.getId());
    }

    /**
     * 3. Satıcının Sipariş Durumunu Güncellemesi
     * Kargolandı veya Tamamlandı gibi durum değişiklikleri için.
     */
    @PostMapping("/update-status/{orderId}")
    @ResponseBody
    @Transactional
    public String updateOrderStatus(@PathVariable Long orderId, @RequestParam String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Sipariş bulunamadı!"));

        order.setStatus(status);
        orderRepository.save(order);

        return "Sipariş durumu '" + status + "' olarak başarıyla güncellendi.";
    }
}