// OrderMapper.java
package org.example.elder_system.mapper;


import org.example.elder_system.entity.Order;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderMapper extends BaseMapper<Order, Integer> {

    Optional<Order> findByRequestId(Integer requestId);

    List<Order> findBySubmitId(Integer submitId);

    List<Order> findByElderId(Integer elderId);

    List<Order> findByStaffId(Integer staffId);

    List<Order> findByServiceId(Integer serviceId);

    List<Order> findByFinishStatus(String finishStatus);

    List<Order> findByPaymentStatus(String paymentStatus);

    List<Order> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    int updateFinishStatus(Integer orderId, String finishStatus);

    int updatePaymentStatus(Integer orderId, String paymentStatus);

    int addPayment(Integer orderId, BigDecimal amount);
}