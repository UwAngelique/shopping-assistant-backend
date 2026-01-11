package shopping_assistant.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import shopping_assistant.backend.model.OrderTransaction;
import shopping_assistant.backend.service.ReportService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/sales")
    public ResponseEntity<Map<String, Object>> getSalesReport() {
        Map<String, Object> report = reportService.getSalesReport();
        return ResponseEntity.ok(report);
    }

    @GetMapping("/products")
    public ResponseEntity<Map<String, Object>> getProductStatistics() {
        Map<String, Object> stats = reportService.getProductStatistics();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/orders/status")
    public ResponseEntity<Map<String, Long>> getOrderStatusStatistics() {
        Map<String, Long> stats = reportService.getOrderStatusStatistics();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/payments")
    public ResponseEntity<Map<String, Object>> getPaymentStatistics() {
        Map<String, Object> stats = reportService.getPaymentStatistics();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/orders/recent")
    public ResponseEntity<List<OrderTransaction>> getRecentOrders(@RequestParam(defaultValue = "10") int limit) {
        List<OrderTransaction> orders = reportService.getRecentOrders(limit);
        return ResponseEntity.ok(orders);
    }
}

