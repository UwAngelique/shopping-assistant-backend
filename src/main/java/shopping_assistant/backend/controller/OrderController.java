package shopping_assistant.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import shopping_assistant.backend.model.OrderTransaction;
import shopping_assistant.backend.service.OrderService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/create")
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest request) {
        // Validate that either userId or guest info is provided
        if (request.getUserId() == null) {
            // Guest checkout - validate guest fields
            if (request.getGuestEmail() == null || request.getGuestEmail().trim().isEmpty()) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "Email is required for guest checkout"));
            }
            if (request.getGuestName() == null || request.getGuestName().trim().isEmpty()) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "Name is required for guest checkout"));
            }
        }

        if (request.getItems() == null || request.getItems().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Order items are required"));
        }

        // Use shippingAddress from request, or fall back to guestAddress for guest checkout
        String shippingAddress = request.getShippingAddress();
        if ((shippingAddress == null || shippingAddress.trim().isEmpty()) && request.getGuestAddress() != null) {
            shippingAddress = request.getGuestAddress();
        }

        if (shippingAddress == null || shippingAddress.trim().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Shipping address is required"));
        }

        try {
            OrderTransaction order = orderService.createOrder(
                    request.getUserId(),
                    request.getItems(),
                    shippingAddress,
                    request.getPhone(),
                    request.getPaymentMethod(),
                    request.getGuestName(),
                    request.getGuestEmail(),
                    request.getGuestAddress()
            );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message", "Order created successfully",
                            "order", order
                    ));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserOrders(@PathVariable Long userId) {
        try {
            List<OrderTransaction> orders = orderService.getUserOrders(userId);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch orders"));
        }
    }

    @GetMapping("/{orderNumber}")
    public ResponseEntity<?> getOrderByOrderNumber(@PathVariable String orderNumber) {
        try {
            return orderService.getOrderByOrderNumber(orderNumber)
                    .<ResponseEntity<?>>map(order -> ResponseEntity.ok(order))
                    .orElse(ResponseEntity
                            .status(HttpStatus.NOT_FOUND)
                            .body(Map.of("error", "Order not found")));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch order"));
        }
    }

    // Get all orders (for seller dashboard)
    @GetMapping("/all")
    public ResponseEntity<?> getAllOrders() {
        try {
            List<OrderTransaction> orders = orderService.getAllOrders();
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch orders"));
        }
    }

    // Update order status
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String status = request.get("status");
        if (status == null || status.trim().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Status is required"));
        }

        try {
            OrderTransaction order = orderService.updateOrderStatus(id, status);
            return ResponseEntity.ok(Map.of(
                    "message", "Order status updated successfully",
                    "order", order
            ));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Update payment status
    @PutMapping("/{id}/payment")
    public ResponseEntity<?> updatePaymentStatus(@PathVariable Long id, @RequestBody PaymentStatusRequest request) {
        try {
            OrderTransaction order = orderService.updatePaymentStatus(
                    id,
                    request.getIsPaid(),
                    request.getPaymentStatus()
            );
            return ResponseEntity.ok(Map.of(
                    "message", "Payment status updated successfully",
                    "order", order
            ));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Inner class for payment status request
    public static class PaymentStatusRequest {
        private Boolean isPaid;
        private String paymentStatus;

        public Boolean getIsPaid() {
            return isPaid;
        }

        public void setIsPaid(Boolean isPaid) {
            this.isPaid = isPaid;
        }

        public String getPaymentStatus() {
            return paymentStatus;
        }

        public void setPaymentStatus(String paymentStatus) {
            this.paymentStatus = paymentStatus;
        }
    }

    // Request class
    public static class OrderRequest {
        private Long userId;
        private List<OrderService.OrderItemRequest> items;
        private String shippingAddress;
        private String phone;
        private String paymentMethod;
        // Guest checkout fields
        private String guestName;
        private String guestEmail;
        private String guestAddress;

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public List<OrderService.OrderItemRequest> getItems() { return items; }
        public void setItems(List<OrderService.OrderItemRequest> items) { this.items = items; }
        public String getShippingAddress() { return shippingAddress; }
        public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
        public String getGuestName() { return guestName; }
        public void setGuestName(String guestName) { this.guestName = guestName; }
        public String getGuestEmail() { return guestEmail; }
        public void setGuestEmail(String guestEmail) { this.guestEmail = guestEmail; }
        public String getGuestAddress() { return guestAddress; }
        public void setGuestAddress(String guestAddress) { this.guestAddress = guestAddress; }
    }
}

