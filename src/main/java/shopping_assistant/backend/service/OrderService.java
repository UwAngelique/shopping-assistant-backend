package shopping_assistant.backend.service;

import org.springframework.stereotype.Service;
import shopping_assistant.backend.model.OrderTransaction;
import shopping_assistant.backend.model.OrderTransactionList;
import shopping_assistant.backend.model.User;
import shopping_assistant.backend.repository.OrderTransactionRepository;
import shopping_assistant.backend.repository.UserRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderTransactionRepository orderTransactionRepository;
    private final UserRepository userRepository;

    public OrderService(OrderTransactionRepository orderTransactionRepository, UserRepository userRepository) {
        this.orderTransactionRepository = orderTransactionRepository;
        this.userRepository = userRepository;
    }

    public OrderTransaction createOrder(Long userId, List<OrderItemRequest> items, String shippingAddress, String phone) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        User user = userOpt.get();

        // Calculate total
        Double totalAmount = items.stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();

        // Generate order number
        String orderNumber = "ORD-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Create order transaction
        OrderTransaction orderTransaction = new OrderTransaction(user, orderNumber, totalAmount);
        orderTransaction.setShippingAddress(shippingAddress);
        orderTransaction.setPhone(phone);
        orderTransaction.setStatus("OPEN"); // Default status is OPEN

        // Create order items
        List<OrderTransactionList> orderItems = new ArrayList<>();
        for (OrderItemRequest item : items) {
            OrderTransactionList orderItem = new OrderTransactionList(
                    orderTransaction,
                    item.getProductName(),
                    item.getPrice(),
                    item.getQuantity()
            );
            orderItems.add(orderItem);
        }

        orderTransaction.setItems(orderItems);
        return orderTransactionRepository.save(orderTransaction);
    }

    public List<OrderTransaction> getUserOrders(Long userId) {
        return orderTransactionRepository.findByUserId(userId);
    }

    public Optional<OrderTransaction> getOrderByOrderNumber(String orderNumber) {
        return orderTransactionRepository.findByOrderNumber(orderNumber);
    }

    // Update order status
    public OrderTransaction updateOrderStatus(Long orderId, String status) {
        Optional<OrderTransaction> orderOpt = orderTransactionRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            throw new RuntimeException("Order not found");
        }

        OrderTransaction order = orderOpt.get();
        // Validate status
        List<String> validStatuses = List.of("OPEN", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED");
        if (!validStatuses.contains(status.toUpperCase())) {
            throw new RuntimeException("Invalid status. Must be one of: " + String.join(", ", validStatuses));
        }

        order.setStatus(status.toUpperCase());
        return orderTransactionRepository.save(order);
    }

    // Update payment status
    public OrderTransaction updatePaymentStatus(Long orderId, Boolean isPaid, String paymentStatus) {
        Optional<OrderTransaction> orderOpt = orderTransactionRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            throw new RuntimeException("Order not found");
        }

        OrderTransaction order = orderOpt.get();
        
        if (isPaid != null) {
            order.setIsPaid(isPaid);
        }

        if (paymentStatus != null && !paymentStatus.trim().isEmpty()) {
            List<String> validPaymentStatuses = List.of("PENDING", "PAID", "FAILED", "REFUNDED");
            if (!validPaymentStatuses.contains(paymentStatus.toUpperCase())) {
                throw new RuntimeException("Invalid payment status. Must be one of: " + String.join(", ", validPaymentStatuses));
            }
            order.setPaymentStatus(paymentStatus.toUpperCase());
        }

        return orderTransactionRepository.save(order);
    }

    // Get all orders (for seller dashboard)
    public List<OrderTransaction> getAllOrders() {
        return orderTransactionRepository.findAll();
    }

    // Inner class for order item request
    public static class OrderItemRequest {
        private String productName;
        private Double price;
        private Integer quantity;

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public Double getPrice() {
            return price;
        }

        public void setPrice(Double price) {
            this.price = price;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
}

