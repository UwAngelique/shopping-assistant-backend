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
        OrderTransaction order = new OrderTransaction(user, orderNumber, totalAmount);
        order.setShippingAddress(shippingAddress);
        order.setPhone(phone);
        order.setStatus("CONFIRMED");

        // Create order items
        List<OrderTransactionList> orderItems = new ArrayList<>();
        for (OrderItemRequest item : items) {
            OrderTransactionList orderItem = new OrderTransactionList(
                    order,
                    item.getProductName(),
                    item.getPrice(),
                    item.getQuantity()
            );
            orderItems.add(orderItem);
        }

        order.setItems(orderItems);
        return orderTransactionRepository.save(order);
    }

    public List<OrderTransaction> getUserOrders(Long userId) {
        return orderTransactionRepository.findByUserId(userId);
    }

    public Optional<OrderTransaction> getOrderByOrderNumber(String orderNumber) {
        return orderTransactionRepository.findByOrderNumber(orderNumber);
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

