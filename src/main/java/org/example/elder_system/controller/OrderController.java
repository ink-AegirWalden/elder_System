package org.example.elder_system.controller;

import lombok.RequiredArgsConstructor;
import org.example.elder_system.service.OrderService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.OrderDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/{orderId}")
    public ResponseEntity<CommonDTO> getOrder(@PathVariable Integer orderId) {
        return ResponseEntity.ok(orderService.getOrder(orderId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<PageDTO<OrderDTO>> getUserOrders(@PathVariable Integer userId,
                                                           @RequestParam(defaultValue = "1") Integer pageNum,
                                                           @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(orderService.getUserOrders(userId, pageNum, pageSize));
    }

    @GetMapping("/staff/{staffId}")
    public ResponseEntity<PageDTO<OrderDTO>> getStaffOrders(@PathVariable Integer staffId,
                                                            @RequestParam(defaultValue = "1") Integer pageNum,
                                                            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(orderService.getStaffOrders(staffId, pageNum, pageSize));
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<CommonDTO> updateOrderStatus(@PathVariable Integer orderId,
                                                       @RequestParam String status) {
        return ResponseEntity.ok(orderService.updateOrderStatus(orderId, status));
    }

    @PostMapping("/{orderId}/payment")
    public ResponseEntity<CommonDTO> addPayment(@PathVariable Integer orderId,
                                                @RequestParam BigDecimal amount,
                                                @RequestParam String paymentMethod) {
        return ResponseEntity.ok(orderService.addPayment(orderId, amount, paymentMethod));
    }

    @GetMapping("/statistics")
    public ResponseEntity<CommonDTO> getOrderStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return ResponseEntity.ok(orderService.getOrderStatistics(startTime, endTime));
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<CommonDTO> cancelOrder(@PathVariable Integer orderId,
                                                 @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(orderService.cancelOrder(orderId, reason));
    }

    @PostMapping("/{orderId}/complete")
    public ResponseEntity<CommonDTO> completeOrder(@PathVariable Integer orderId,
                                                   @RequestParam(required = false) String remarks) {
        return ResponseEntity.ok(orderService.completeOrder(orderId, remarks));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<OrderDTO>> getOrdersByStatus(@PathVariable String status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }

    @GetMapping("/search")
    public ResponseEntity<PageDTO<OrderDTO>> searchOrders(@RequestParam(required = false) String keyword,
                                                          @RequestParam(required = false) String status,
                                                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                                                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
                                                          @RequestParam(defaultValue = "1") Integer pageNum,
                                                          @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(orderService.searchOrders(keyword, status, startTime, endTime, pageNum, pageSize));
    }
}
