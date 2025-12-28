package org.example.elder_system.service;

import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.OrderDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public interface OrderService {

    CommonDTO getOrder(Integer orderId);
    PageDTO<OrderDTO> getUserOrders(Integer userId, Integer pageNum, Integer pageSize);
    PageDTO<OrderDTO> getStaffOrders(Integer staffId, Integer pageNum, Integer pageSize);
    CommonDTO updateOrderStatus(Integer orderId, String status);
    CommonDTO addPayment(Integer orderId, BigDecimal amount, String paymentMethod);
    CommonDTO getOrderStatistics(LocalDateTime startTime, LocalDateTime endTime);
    CommonDTO cancelOrder(Integer orderId, String reason);
    CommonDTO completeOrder(Integer orderId, String remarks);
    List<OrderDTO> getOrdersByStatus(String status);
    PageDTO<OrderDTO> searchOrders(String keyword, String status,
                                   LocalDateTime startTime, LocalDateTime endTime,
                                   Integer pageNum, Integer pageSize);
}