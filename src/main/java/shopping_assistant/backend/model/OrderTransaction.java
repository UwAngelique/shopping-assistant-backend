package shopping_assistant.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "order_transaction")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class OrderTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"password", "createdAt"})
    private User user;

    @Column(name = "order_number", nullable = false, unique = true)
    private String orderNumber;

    @Column(nullable = false)
    private Double totalAmount;

    @Column
    private String status; // OPEN, CONFIRMED, SHIPPED, DELIVERED, CANCELLED

    @Column(name = "payment_status")
    private String paymentStatus; // PENDING, PAID, FAILED, REFUNDED

    @Column(name = "is_paid")
    private Boolean isPaid; // true if payment is completed

    @Column
    private String shippingAddress;

    @Column
    private String phone;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod; // MOMO_CODE, MTN_NUMBER, TIGO_NUMBER, AIRTEL_NUMBER, ON_DELIVERY

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "orderTransaction", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<OrderTransactionList> items;

    // Constructors
    public OrderTransaction() {
        this.createdAt = LocalDateTime.now();
        this.status = "OPEN";
        this.paymentStatus = "PENDING";
        this.isPaid = false;
    }

    public OrderTransaction(User user, String orderNumber, Double totalAmount) {
        this.user = user;
        this.orderNumber = orderNumber;
        this.totalAmount = totalAmount;
        this.createdAt = LocalDateTime.now();
        this.status = "OPEN";
        this.paymentStatus = "PENDING";
        this.isPaid = false;
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public Boolean getIsPaid() {
        return isPaid != null ? isPaid : false;
    }

    public void setIsPaid(Boolean isPaid) {
        this.isPaid = isPaid != null ? isPaid : false;
        if (this.isPaid) {
            this.paymentStatus = "PAID";
        } else if (this.paymentStatus == null || this.paymentStatus.equals("PAID")) {
            this.paymentStatus = "PENDING";
        }
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<OrderTransactionList> getItems() {
        return items;
    }

    public void setItems(List<OrderTransactionList> items) {
        this.items = items;
    }
}

