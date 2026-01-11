package shopping_assistant.backend.service;

import org.springframework.stereotype.Service;
import shopping_assistant.backend.model.OrderTransaction;
import shopping_assistant.backend.model.Product;
import shopping_assistant.backend.repository.OrderTransactionRepository;
import shopping_assistant.backend.repository.ProductRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final OrderTransactionRepository orderTransactionRepository;
    private final ProductRepository productRepository;

    public ReportService(OrderTransactionRepository orderTransactionRepository, ProductRepository productRepository) {
        this.orderTransactionRepository = orderTransactionRepository;
        this.productRepository = productRepository;
    }

    // Sales Report
    public Map<String, Object> getSalesReport() {
        List<OrderTransaction> allOrders = orderTransactionRepository.findAll();
        
        double totalSales = allOrders.stream()
                .filter(order -> order.getIsPaid() != null && order.getIsPaid())
                .mapToDouble(OrderTransaction::getTotalAmount)
                .sum();

        long totalOrders = allOrders.size();
        long paidOrders = allOrders.stream()
                .filter(order -> order.getIsPaid() != null && order.getIsPaid())
                .count();
        long pendingOrders = allOrders.stream()
                .filter(order -> order.getStatus() != null && order.getStatus().equals("PENDING"))
                .count();
        long deliveredOrders = allOrders.stream()
                .filter(order -> order.getStatus() != null && order.getStatus().equals("DELIVERED"))
                .count();

        Map<String, Object> report = new HashMap<>();
        report.put("totalSales", totalSales);
        report.put("totalOrders", totalOrders);
        report.put("paidOrders", paidOrders);
        report.put("pendingOrders", pendingOrders);
        report.put("deliveredOrders", deliveredOrders);
        report.put("unpaidOrders", totalOrders - paidOrders);
        
        return report;
    }

    // Product Statistics
    public Map<String, Object> getProductStatistics() {
        List<Product> allProducts = productRepository.findAll();
        
        long totalProducts = allProducts.size();
        long inStockProducts = allProducts.stream()
                .filter(p -> p.getQuantity() != null && p.getQuantity() > 0)
                .count();
        long outOfStockProducts = allProducts.stream()
                .filter(p -> p.getQuantity() == null || p.getQuantity() == 0)
                .count();
        
        int totalStockQuantity = allProducts.stream()
                .mapToInt(p -> p.getQuantity() != null ? p.getQuantity() : 0)
                .sum();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProducts", totalProducts);
        stats.put("inStockProducts", inStockProducts);
        stats.put("outOfStockProducts", outOfStockProducts);
        stats.put("totalStockQuantity", totalStockQuantity);
        
        return stats;
    }

    // Order Statistics by Status
    public Map<String, Long> getOrderStatusStatistics() {
        List<OrderTransaction> allOrders = orderTransactionRepository.findAll();
        
        Map<String, Long> statusCount = new HashMap<>();
        statusCount.put("PENDING", 0L);
        statusCount.put("CONFIRMED", 0L);
        statusCount.put("SHIPPED", 0L);
        statusCount.put("DELIVERED", 0L);
        statusCount.put("CANCELLED", 0L);

        for (OrderTransaction order : allOrders) {
            String status = order.getStatus() != null ? order.getStatus() : "PENDING";
            statusCount.put(status, statusCount.getOrDefault(status, 0L) + 1);
        }

        return statusCount;
    }

    // Payment Statistics
    public Map<String, Object> getPaymentStatistics() {
        List<OrderTransaction> allOrders = orderTransactionRepository.findAll();
        
        long paidOrders = allOrders.stream()
                .filter(order -> order.getIsPaid() != null && order.getIsPaid())
                .count();
        long unpaidOrders = allOrders.size() - paidOrders;
        
        double paidAmount = allOrders.stream()
                .filter(order -> order.getIsPaid() != null && order.getIsPaid())
                .mapToDouble(OrderTransaction::getTotalAmount)
                .sum();
        
        double unpaidAmount = allOrders.stream()
                .filter(order -> order.getIsPaid() == null || !order.getIsPaid())
                .mapToDouble(OrderTransaction::getTotalAmount)
                .sum();

        Map<String, Object> stats = new HashMap<>();
        stats.put("paidOrders", paidOrders);
        stats.put("unpaidOrders", unpaidOrders);
        stats.put("paidAmount", paidAmount);
        stats.put("unpaidAmount", unpaidAmount);
        
        return stats;
    }

    // Recent Orders
    public List<OrderTransaction> getRecentOrders(int limit) {
        return orderTransactionRepository.findAll().stream()
                .sorted((a, b) -> {
                    if (a.getCreatedAt() == null || b.getCreatedAt() == null) {
                        return 0;
                    }
                    return b.getCreatedAt().compareTo(a.getCreatedAt());
                })
                .limit(limit > 0 ? limit : 10)
                .collect(Collectors.toList());
    }
}

