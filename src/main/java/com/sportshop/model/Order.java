package com.sportshop.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id") private User user;
    @Column(nullable = false) private BigDecimal total;
    private String shippingAddress;
    private String phone;
    private String note;
    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    // Phương thức thanh toán: tiền mặt khi nhận hàng hoặc chuyển khoản online qua VNPay
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PaymentMethod paymentMethod = PaymentMethod.COD;

    // Trạng thái thanh toán - tách riêng khỏi Status (trạng thái giao hàng) vì 2 khái niệm khác nhau:
    // 1 đơn COD có thể đang SHIPPING nhưng vẫn UNPAID cho tới khi giao xong mới thu tiền.
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    @Column(updatable = false) private LocalDateTime createdAt;
    @PrePersist public void prePersist() { this.createdAt = LocalDateTime.now(); }
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> items;

    public enum Status { PENDING, CONFIRMED, SHIPPING, DONE, CANCELLED }
    public enum PaymentMethod { COD, VNPAY }
    public enum PaymentStatus { UNPAID, PAID, FAILED }
}