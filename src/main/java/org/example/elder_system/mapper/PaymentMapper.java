// PaymentMapper.java
package org.example.elder_system.mapper;


import org.example.elder_system.entity.Payment;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentMapper extends BaseMapper<Payment, Integer> {

    List<Payment> findByOrderId(Integer orderId);

    List<Payment> findByPayerId(Integer payerId);

    List<Payment> findByPaymentMethod(String paymentMethod);

    List<Payment> findByPaymentStatus(String paymentStatus);

    Optional<Payment> findByTransactionNo(String transactionNo);

    List<Payment> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    int updatePaymentStatus(Integer paymentId, String paymentStatus, LocalDateTime paidAt);

    BigDecimal getTotalPaidAmount(Integer orderId);
}