package shopping_assistant.backend.service;

import org.springframework.stereotype.Service;
import shopping_assistant.backend.model.OrderTransaction;
import shopping_assistant.backend.model.OrderTransactionList;
import shopping_assistant.backend.model.Product;
import shopping_assistant.backend.model.User;
import shopping_assistant.backend.repository.OrderTransactionRepository;
import shopping_assistant.backend.repository.ProductRepository;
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
    private final ProductRepository productRepository;
    private final ReferralService referralService;

    public OrderService(OrderTransactionRepository orderTransactionRepository, UserRepository userRepository, ProductRepository productRepository, ReferralService referralService) {
        this.orderTransactionRepository = orderTransactionRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.referralService = referralService;
    }

    public OrderTransaction createOrder(Long userId, List<OrderItemRequest> items, String shippingAddress, String phone) {
        return createOrder(userId, items, shippingAddress, phone, null);
    }

    public OrderTransaction createOrder(Long userId, List<OrderItemRequest> items, String shippingAddress, String phone, String paymentMethod) {
        return createOrder(userId, items, shippingAddress, phone, paymentMethod, null, null, null);
    }

    public OrderTransaction createOrder(Long userId, List<OrderItemRequest> items, String shippingAddress, String phone, String paymentMethod, String guestName, String guestEmail, String guestAddress) {
        User user;
        
        if (userId != null) {
            // Existing user checkout
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                throw new RuntimeException("User not found");
            }
            user = userOpt.get();
        } else {
            // Guest checkout - create or find guest user
            if (guestEmail == null || guestEmail.trim().isEmpty()) {
                throw new RuntimeException("Email is required for guest checkout");
            }
            if (guestName == null || guestName.trim().isEmpty()) {
                throw new RuntimeException("Name is required for guest checkout");
            }
            
            // Check if user with this email already exists
            Optional<User> existingUser = userRepository.findByEmail(guestEmail.trim().toLowerCase());
            if (existingUser.isPresent()) {
                user = existingUser.get();
                // Update user info if provided
                if (guestName != null && !guestName.trim().isEmpty()) {
                    user.setName(guestName.trim());
                }
                if (guestAddress != null && !guestAddress.trim().isEmpty()) {
                    user.setAddress(guestAddress.trim());
                }
                if (phone != null && !phone.trim().isEmpty()) {
                    user.setPhone(phone);
                }
                user = userRepository.save(user);
            } else {
                // Create new guest user with temporary password
                String tempPassword = "GUEST_" + System.currentTimeMillis();
                user = new User(guestEmail.trim().toLowerCase(), tempPassword, guestName.trim(), "BUYER");
                if (guestAddress != null && !guestAddress.trim().isEmpty()) {
                    user.setAddress(guestAddress.trim());
                }
                if (phone != null && !phone.trim().isEmpty()) {
                    user.setPhone(phone);
                }
                user = userRepository.save(user);
            }
        }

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
        orderTransaction.setPaymentMethod(paymentMethod);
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
        String oldStatus = order.getStatus();
        
        // Validate status
        List<String> validStatuses = List.of("OPEN", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED");
        if (!validStatuses.contains(status.toUpperCase())) {
            throw new RuntimeException("Invalid status. Must be one of: " + String.join(", ", validStatuses));
        }

        String newStatus = status.toUpperCase();
        order.setStatus(newStatus);
        
        // Handle stock reduction/restoration based on status changes
        handleStockUpdate(order, oldStatus, newStatus);
        
        return orderTransactionRepository.save(order);
    }
    
    // Handle stock updates when order status changes
    private void handleStockUpdate(OrderTransaction order, String oldStatus, String newStatus) {
        // Only reduce stock when order is DELIVERED (final status)
        // Only restore stock if order was DELIVERED and is now being cancelled
        
        // If order is being cancelled and was previously DELIVERED, restore stock
        if ("CANCELLED".equals(newStatus) && "DELIVERED".equals(oldStatus)) {
            restoreStock(order);
        }
        // If order status is changing to DELIVERED, reduce stock
        else if ("DELIVERED".equals(newStatus) && !"DELIVERED".equals(oldStatus)) {
            reduceStock(order);
        }
        // If order was cancelled and is now being DELIVERED, reduce stock
        else if ("DELIVERED".equals(newStatus) && "CANCELLED".equals(oldStatus)) {
            reduceStock(order);
        }
    }
    
    // Reduce product stock based on order items
    private void reduceStock(OrderTransaction order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            return;
        }
        
        for (OrderTransactionList orderItem : order.getItems()) {
            String productName = orderItem.getProductName();
            Integer quantityToReduce = orderItem.getQuantity();
            
            // Find products by name (case-insensitive) - may return multiple if duplicates exist
            List<Product> products = productRepository.findByNameIgnoreCase(productName);
            
            if (!products.isEmpty()) {
                // Use the first product found (or could use the most recent one)
                Product product = products.get(0);
                int currentStock = product.getQuantity();
                int newStock = currentStock - quantityToReduce;
                
                // Prevent negative stock
                if (newStock < 0) {
                    throw new RuntimeException(
                        String.format("Insufficient stock for product '%s'. Available: %d, Required: %d", 
                            productName, currentStock, quantityToReduce)
                    );
                }
                
                product.setQuantity(newStock);
                productRepository.save(product);
            } else {
                // Log warning but don't fail - product might have been deleted
                System.out.println("Warning: Product '" + productName + "' not found for stock reduction");
            }
        }
    }
    
    // Restore product stock when order is cancelled
    private void restoreStock(OrderTransaction order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            return;
        }
        
        for (OrderTransactionList orderItem : order.getItems()) {
            String productName = orderItem.getProductName();
            Integer quantityToRestore = orderItem.getQuantity();
            
            // Find products by name (case-insensitive) - may return multiple if duplicates exist
            List<Product> products = productRepository.findByNameIgnoreCase(productName);
            
            if (!products.isEmpty()) {
                // Use the first product found (or could use the most recent one)
                Product product = products.get(0);
                int currentStock = product.getQuantity();
                product.setQuantity(currentStock + quantityToRestore);
                productRepository.save(product);
            } else {
                // Log warning but don't fail - product might have been deleted
                System.out.println("Warning: Product '" + productName + "' not found for stock restoration");
            }
        }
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

        order = orderTransactionRepository.save(order);
        if (Boolean.TRUE.equals(order.getIsPaid()) && "PAID".equals(order.getPaymentStatus())) {
            referralService.recordEarningForOrder(order);
        }
        return order;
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

