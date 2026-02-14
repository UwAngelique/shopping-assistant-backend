package shopping_assistant.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Records commission earned when a referred user makes a paid order.
 * Referrer earns a percentage of the order total (e.g. 10%).
 */
@Entity
@Table(name = "referral_earning")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ReferralEarning {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "referrer_id", nullable = false)
    @JsonIgnoreProperties({"password", "createdAt", "referredBy"})
    private User referrer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "referred_user_id", nullable = false)
    @JsonIgnoreProperties({"password", "createdAt", "referredBy"})
    private User referredUser;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "order_transaction_id", nullable = false)
    @JsonIgnoreProperties({"user", "items"})
    private OrderTransaction orderTransaction;

    /** Commission amount (e.g. 10% of order total). */
    @Column(nullable = false)
    private Double amount;

    /** PENDING = not yet paid out; PAID = paid to referrer. */
    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public ReferralEarning() {
        this.createdAt = LocalDateTime.now();
    }

    public ReferralEarning(User referrer, User referredUser, OrderTransaction orderTransaction, Double amount) {
        this.referrer = referrer;
        this.referredUser = referredUser;
        this.orderTransaction = orderTransaction;
        this.amount = amount;
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getReferrer() { return referrer; }
    public void setReferrer(User referrer) { this.referrer = referrer; }
    public User getReferredUser() { return referredUser; }
    public void setReferredUser(User referredUser) { this.referredUser = referredUser; }
    public OrderTransaction getOrderTransaction() { return orderTransaction; }
    public void setOrderTransaction(OrderTransaction orderTransaction) { this.orderTransaction = orderTransaction; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
