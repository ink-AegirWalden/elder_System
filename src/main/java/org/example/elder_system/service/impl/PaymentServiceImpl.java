package org.example.elder_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.elder_system.entity.Order;
import org.example.elder_system.entity.Payment;
import org.example.elder_system.mapper.OrderMapper;
import org.example.elder_system.mapper.PaymentMapper;
import org.example.elder_system.service.PaymentService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.example.elder_system.service.dto.PaymentDTO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentMapper paymentMapper;
    private final OrderMapper orderMapper;

    /**
     * 创建支付记录
     */
    @Override
    @Transactional
    public CommonDTO createPayment(PaymentDTO paymentDTO) {
        try {
            // 参数验证
            if (paymentDTO == null) {
                return CommonDTO.error("支付信息不能为空");
            }

            if (paymentDTO.getOrderId() == null) {
                return CommonDTO.error("订单ID不能为空");
            }

            if (paymentDTO.getAmount() == null || paymentDTO.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                return CommonDTO.error("支付金额必须大于0");
            }

            if (!StringUtils.hasText(paymentDTO.getPaymentMethod())) {
                return CommonDTO.error("支付方式不能为空");
            }

            if (!isValidPaymentMethod(paymentDTO.getPaymentMethod())) {
                return CommonDTO.error("支付方式无效，应为：wechat, alipay, bank_transfer, cash, card");
            }

            // 检查订单是否存在
            Optional<Order> orderOpt = orderMapper.findById(paymentDTO.getOrderId());
            if (orderOpt.isEmpty()) {
                return CommonDTO.error(404, "订单不存在");
            }

            Order order = orderOpt.get();

            // 检查订单状态是否允许支付
            if (!canOrderAcceptPayment(order)) {
                return CommonDTO.error("订单当前状态不允许支付");
            }

            // 生成交易流水号
            String transactionNo = generateTransactionNo(paymentDTO.getPaymentMethod());

            // 转换DTO为Entity
            Payment payment = new Payment();
            BeanUtils.copyProperties(paymentDTO, payment);

            // 设置默认值
            payment.setTransactionNo(transactionNo);
            payment.setPaymentStatus("pending");
            payment.setRefundAmount(BigDecimal.ZERO);

            LocalDateTime now = LocalDateTime.now();
            payment.setCreatedAt(now);
            payment.setUpdatedAt(now);

            // 插入支付记录
            int result = paymentMapper.insert(payment);
            if (result <= 0) {
                return CommonDTO.error("创建支付记录失败");
            }

            log.info("创建支付记录成功，paymentId: {}, orderId: {}, amount: {}, transactionNo: {}",
                    payment.getPaymentId(), payment.getOrderId(), payment.getAmount(), transactionNo);

            PaymentDTO responseDTO = convertToDTO(payment);
            return CommonDTO.success("支付记录创建成功", responseDTO);
        } catch (Exception e) {
            log.error("创建支付记录失败", e);
            throw new RuntimeException("创建支付记录失败：" + e.getMessage());
        }
    }

    /**
     * 处理支付（支付成功回调）
     */
    @Override
    @Transactional
    public CommonDTO processPayment(Integer paymentId, String transactionNo) {
        try {
            // 参数验证
            if (paymentId == null) {
                return CommonDTO.error("支付ID不能为空");
            }

            if (!StringUtils.hasText(transactionNo)) {
                return CommonDTO.error("交易流水号不能为空");
            }

            // 检查支付记录是否存在
            Optional<Payment> paymentOpt = paymentMapper.findById(paymentId);
            if (paymentOpt.isEmpty()) {
                return CommonDTO.error(404, "支付记录不存在");
            }

            Payment payment = paymentOpt.get();

            // 检查支付状态
            if (!"pending".equals(payment.getPaymentStatus())) {
                return CommonDTO.error("支付记录状态异常，无法处理");
            }

            // 更新交易流水号
            if (!StringUtils.hasText(payment.getTransactionNo())) {
                payment.setTransactionNo(transactionNo);
            } else if (!payment.getTransactionNo().equals(transactionNo)) {
                return CommonDTO.error("交易流水号不匹配");
            }

            // 更新支付状态为成功
            LocalDateTime now = LocalDateTime.now();
            int result = paymentMapper.updatePaymentStatus(paymentId, "success", now);
            if (result <= 0) {
                return CommonDTO.error("更新支付状态失败");
            }

            // 更新支付记录
            payment.setPaymentStatus("success");
            payment.setPaidAt(now);
            payment.setUpdatedAt(now);

            // 更新订单支付信息
            updateOrderPayment(payment.getOrderId(), payment.getAmount());

            log.info("支付处理成功，paymentId: {}, transactionNo: {}, amount: {}",
                    paymentId, transactionNo, payment.getAmount());

            PaymentDTO responseDTO = convertToDTO(payment);
            return CommonDTO.success("支付处理成功", responseDTO);
        } catch (Exception e) {
            log.error("处理支付失败，paymentId: {}, transactionNo: {}", paymentId, transactionNo, e);
            throw new RuntimeException("处理支付失败：" + e.getMessage());
        }
    }

    /**
     * 退款处理
     */
    @Override
    @Transactional
    public CommonDTO refundPayment(Integer paymentId, BigDecimal amount, String reason) {
        try {
            // 参数验证
            if (paymentId == null) {
                return CommonDTO.error("支付ID不能为空");
            }

            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return CommonDTO.error("退款金额必须大于0");
            }

            // 检查支付记录是否存在
            Optional<Payment> paymentOpt = paymentMapper.findById(paymentId);
            if (paymentOpt.isEmpty()) {
                return CommonDTO.error(404, "支付记录不存在");
            }

            Payment payment = paymentOpt.get();

            // 检查支付状态
            if (!"success".equals(payment.getPaymentStatus())) {
                return CommonDTO.error("只有成功的支付记录才能退款");
            }

            // 检查退款金额是否超过支付金额
            if (amount.compareTo(payment.getAmount()) > 0) {
                return CommonDTO.error("退款金额不能超过支付金额");
            }

            // 检查是否已退款
            if (payment.getRefundAmount() != null &&
                    payment.getRefundAmount().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal remainingAmount = payment.getAmount().subtract(payment.getRefundAmount());
                if (amount.compareTo(remainingAmount) > 0) {
                    return CommonDTO.error("退款金额超过可退余额");
                }
            }

            // 更新退款信息
            BigDecimal newRefundAmount = payment.getRefundAmount() != null ?
                    payment.getRefundAmount().add(amount) : amount;

            LocalDateTime now = LocalDateTime.now();
            payment.setRefundAmount(newRefundAmount);
            payment.setRefundTime(now);
            payment.setUpdatedAt(now);

            // 如果全额退款，更新支付状态为已退款
            if (newRefundAmount.compareTo(payment.getAmount()) == 0) {
                payment.setPaymentStatus("refunded");
                paymentMapper.updatePaymentStatus(paymentId, "refunded", now);
            }

            // 更新支付记录
            paymentMapper.update(payment);

            // 更新订单退款信息
            updateOrderRefund(payment.getOrderId(), amount);

            log.info("退款处理成功，paymentId: {}, refundAmount: {}, reason: {}",
                    paymentId, amount, reason);

            Map<String, Object> data = new HashMap<>();
            data.put("paymentId", paymentId);
            data.put("refundAmount", amount);
            data.put("totalRefunded", newRefundAmount);
            data.put("refundTime", now);
            data.put("status", payment.getPaymentStatus());

            return CommonDTO.success("退款处理成功", data);
        } catch (Exception e) {
            log.error("退款处理失败，paymentId: {}, amount: {}", paymentId, amount, e);
            throw new RuntimeException("退款处理失败：" + e.getMessage());
        }
    }

    /**
     * 获取支付详情
     */
    @Override
    public CommonDTO getPayment(Integer paymentId) {
        try {
            if (paymentId == null) {
                return CommonDTO.error("支付ID不能为空");
            }

            Optional<Payment> paymentOpt = paymentMapper.findById(paymentId);
            if (paymentOpt.isEmpty()) {
                return CommonDTO.error(404, "支付记录不存在");
            }

            PaymentDTO paymentDTO = convertToDTO(paymentOpt.get());
            return CommonDTO.success(paymentDTO);
        } catch (Exception e) {
            log.error("获取支付详情失败，paymentId: {}", paymentId, e);
            return CommonDTO.error("获取支付详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取订单的支付记录（分页）
     */
    @Override
    public PageDTO<PaymentDTO> getOrderPayments(Integer orderId, Integer pageNum, Integer pageSize) {
        try {
            // 参数验证
            if (orderId == null) {
                return new PageDTO<>(1, 10, 0L, Collections.emptyList());
            }

            // 验证分页参数
            if (pageNum == null || pageNum <= 0) pageNum = 1;
            if (pageSize == null || pageSize <= 0) pageSize = 10;

            List<Payment> payments = paymentMapper.findByOrderId(orderId);

            // 按创建时间倒序排序
            payments.sort(Comparator.comparing(Payment::getCreatedAt).reversed());

            // 分页处理
            int total = payments.size();
            int startIndex = (pageNum - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, total);

            List<PaymentDTO> pageList;
            if (startIndex >= total) {
                pageList = Collections.emptyList();
            } else {
                pageList = payments.subList(startIndex, endIndex).stream()
                        .map(this::convertToDTO)
                        .collect(Collectors.toList());
            }

            return new PageDTO<>(pageNum, pageSize, (long) total, pageList);
        } catch (Exception e) {
            log.error("获取订单支付记录失败，orderId: {}", orderId, e);
            return new PageDTO<>(1, 10, 0L, Collections.emptyList());
        }
    }

    /**
     * 获取用户的支付记录（分页）
     */
    @Override
    public PageDTO<PaymentDTO> getUserPayments(Integer userId, Integer pageNum, Integer pageSize) {
        try {
            // 参数验证
            if (userId == null) {
                return new PageDTO<>(1, 10, 0L, Collections.emptyList());
            }

            // 验证分页参数
            if (pageNum == null || pageNum <= 0) pageNum = 1;
            if (pageSize == null || pageSize <= 0) pageSize = 10;

            List<Payment> payments = paymentMapper.findByPayerId(userId);

            // 按创建时间倒序排序
            payments.sort(Comparator.comparing(Payment::getCreatedAt).reversed());

            // 分页处理
            int total = payments.size();
            int startIndex = (pageNum - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, total);

            List<PaymentDTO> pageList;
            if (startIndex >= total) {
                pageList = Collections.emptyList();
            } else {
                pageList = payments.subList(startIndex, endIndex).stream()
                        .map(this::convertToDTO)
                        .collect(Collectors.toList());
            }

            return new PageDTO<>(pageNum, pageSize, (long) total, pageList);
        } catch (Exception e) {
            log.error("获取用户支付记录失败，userId: {}", userId, e);
            return new PageDTO<>(1, 10, 0L, Collections.emptyList());
        }
    }

    /**
     * 获取支付统计信息
     */
    @Override
    public CommonDTO getPaymentStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        try {
            List<Payment> payments;
            if (startTime != null && endTime != null) {
                payments = paymentMapper.findByTimeRange(startTime, endTime);
            } else {
                // 获取最近30天的数据
                endTime = LocalDateTime.now();
                startTime = endTime.minusDays(30);
                payments = paymentMapper.findByTimeRange(startTime, endTime);
            }

            Map<String, Object> statistics = new HashMap<>();

            // 支付总笔数
            statistics.put("totalPayments", payments.size());

            // 按支付状态统计
            Map<String, Long> statusCount = payments.stream()
                    .collect(Collectors.groupingBy(Payment::getPaymentStatus, Collectors.counting()));
            statistics.put("statusStatistics", statusCount);

            // 按支付方式统计
            Map<String, Long> methodCount = payments.stream()
                    .collect(Collectors.groupingBy(Payment::getPaymentMethod, Collectors.counting()));
            statistics.put("paymentMethodStatistics", methodCount);

            // 支付总金额
            BigDecimal totalAmount = payments.stream()
                    .filter(p -> p.getAmount() != null)
                    .map(Payment::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            statistics.put("totalAmount", totalAmount);

            // 退款总金额
            BigDecimal totalRefund = payments.stream()
                    .filter(p -> p.getRefundAmount() != null)
                    .map(Payment::getRefundAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            statistics.put("totalRefund", totalRefund);

            // 实际收入（支付金额 - 退款金额）
            BigDecimal netIncome = totalAmount.subtract(totalRefund);
            statistics.put("netIncome", netIncome);

            // 成功支付金额
            BigDecimal successAmount = payments.stream()
                    .filter(p -> "success".equals(p.getPaymentStatus()))
                    .filter(p -> p.getAmount() != null)
                    .map(Payment::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            statistics.put("successAmount", successAmount);

            // 成功支付笔数
            long successCount = payments.stream()
                    .filter(p -> "success".equals(p.getPaymentStatus()))
                    .count();
            statistics.put("successCount", successCount);

            // 平均支付金额
            BigDecimal averageAmount = payments.size() > 0 ?
                    totalAmount.divide(BigDecimal.valueOf(payments.size()), 2, BigDecimal.ROUND_HALF_UP) :
                    BigDecimal.ZERO;
            statistics.put("averageAmount", averageAmount);

            // 支付趋势（按日期分组）
            Map<String, BigDecimal> dailyTrend = payments.stream()
                    .filter(p -> p.getPaidAt() != null)
                    .collect(Collectors.groupingBy(
                            p -> p.getPaidAt().toLocalDate().toString(),
                            Collectors.reducing(BigDecimal.ZERO, Payment::getAmount, BigDecimal::add)
                    ));
            statistics.put("dailyTrend", dailyTrend);

            return CommonDTO.success("支付统计信息获取成功", statistics);
        } catch (Exception e) {
            log.error("获取支付统计信息失败", e);
            return CommonDTO.error("获取支付统计信息失败：" + e.getMessage());
        }
    }

    /**
     * 获取订单已支付总金额
     */
    @Override
    public BigDecimal getOrderTotalPaid(Integer orderId) {
        try {
            if (orderId == null) {
                return BigDecimal.ZERO;
            }

            BigDecimal totalPaid = paymentMapper.getTotalPaidAmount(orderId);
            return totalPaid != null ? totalPaid : BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("获取订单已支付总金额失败，orderId: {}", orderId, e);
            return BigDecimal.ZERO;
        }
    }

    /**
     * 获取待处理支付列表
     */
    @Override
    public List<PaymentDTO> getPendingPayments() {
        try {
            List<Payment> pendingPayments = paymentMapper.findByPaymentStatus("pending");

            return pendingPayments.stream()
                    .sorted(Comparator.comparing(Payment::getCreatedAt))
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取待处理支付列表失败", e);
            return Collections.emptyList();
        }
    }

    /**
     * 验证支付记录（根据交易流水号）
     */
    @Override
    public CommonDTO verifyPayment(String transactionNo) {
        try {
            if (!StringUtils.hasText(transactionNo)) {
                return CommonDTO.error("交易流水号不能为空");
            }

            Optional<Payment> paymentOpt = paymentMapper.findByTransactionNo(transactionNo);
            if (paymentOpt.isEmpty()) {
                return CommonDTO.error(404, "支付记录不存在");
            }

            Payment payment = paymentOpt.get();
            PaymentDTO paymentDTO = convertToDTO(payment);

            // 检查支付状态
            Map<String, Object> verificationResult = new HashMap<>();
            verificationResult.put("payment", paymentDTO);
            verificationResult.put("isValid", "success".equals(payment.getPaymentStatus()));
            verificationResult.put("message", "success".equals(payment.getPaymentStatus()) ?
                    "支付已验证成功" : "支付状态异常");

            return CommonDTO.success("支付验证完成", verificationResult);
        } catch (Exception e) {
            log.error("验证支付失败，transactionNo: {}", transactionNo, e);
            return CommonDTO.error("验证支付失败：" + e.getMessage());
        }
    }

    /**
     * 转换Payment为PaymentDTO
     */
    private PaymentDTO convertToDTO(Payment payment) {
        if (payment == null) {
            return null;
        }

        PaymentDTO dto = new PaymentDTO();
        BeanUtils.copyProperties(payment, dto);
        return dto;
    }

    /**
     * 验证支付方式是否有效
     */
    private boolean isValidPaymentMethod(String paymentMethod) {
        return paymentMethod.equals("wechat") ||
                paymentMethod.equals("alipay") ||
                paymentMethod.equals("bank_transfer") ||
                paymentMethod.equals("cash") ||
                paymentMethod.equals("card");
    }

    /**
     * 检查订单是否允许支付
     */
    private boolean canOrderAcceptPayment(Order order) {
        // 订单状态为未开始、已支付押金或进行中时可以支付
        String status = order.getFinishStatus();
        return "not_started".equals(status) ||
                "deposit_paid".equals(status) ||
                "in_progress".equals(status);
    }

    /**
     * 生成交易流水号
     */
    private String generateTransactionNo(String paymentMethod) {
        String prefix;
        switch (paymentMethod) {
            case "wechat":
                prefix = "WX";
                break;
            case "alipay":
                prefix = "ALI";
                break;
            case "bank_transfer":
                prefix = "BK";
                break;
            case "cash":
                prefix = "CA";
                break;
            case "card":
                prefix = "CD";
                break;
            default:
                prefix = "PY";
        }

        return prefix + System.currentTimeMillis() + String.format("%04d", (int) (Math.random() * 10000));
    }

    /**
     * 更新订单支付信息
     */
    private void updateOrderPayment(Integer orderId, BigDecimal amount) {
        try {
            Optional<Order> orderOpt = orderMapper.findById(orderId);
            if (orderOpt.isPresent()) {
                Order order = orderOpt.get();

                // 更新订单支付金额
                orderMapper.addPayment(orderId, amount);

                // 更新订单当前支付金额
                BigDecimal currentNowMoney = order.getNowMoney() != null ? order.getNowMoney() : BigDecimal.ZERO;
                order.setNowMoney(currentNowMoney.add(amount));

                // 更新订单支付状态
                if (order.getFinalAmount() != null) {
                    BigDecimal newNowMoney = order.getNowMoney();
                    String paymentStatus;

                    if (newNowMoney.compareTo(BigDecimal.ZERO) == 0) {
                        paymentStatus = "unpaid";
                    } else if (newNowMoney.compareTo(order.getFinalAmount()) < 0) {
                        paymentStatus = "partial";
                    } else {
                        paymentStatus = "paid";
                    }

                    if (!paymentStatus.equals(order.getPaymentStatus())) {
                        orderMapper.updatePaymentStatus(orderId, paymentStatus);
                        order.setPaymentStatus(paymentStatus);
                    }
                }

                order.setUpdatedAt(LocalDateTime.now());
            }
        } catch (Exception e) {
            log.error("更新订单支付信息失败，orderId: {}", orderId, e);
        }
    }

    /**
     * 更新订单退款信息
     */
    private void updateOrderRefund(Integer orderId, BigDecimal refundAmount) {
        try {
            Optional<Order> orderOpt = orderMapper.findById(orderId);
            if (orderOpt.isPresent()) {
                Order order = orderOpt.get();

                // 更新订单当前支付金额（减少退款金额）
                BigDecimal currentNowMoney = order.getNowMoney() != null ? order.getNowMoney() : BigDecimal.ZERO;
                BigDecimal newNowMoney = currentNowMoney.subtract(refundAmount);
                if (newNowMoney.compareTo(BigDecimal.ZERO) < 0) {
                    newNowMoney = BigDecimal.ZERO;
                }

                order.setNowMoney(newNowMoney);

                // 更新订单支付状态
                if (order.getFinalAmount() != null) {
                    String paymentStatus;

                    if (newNowMoney.compareTo(BigDecimal.ZERO) == 0) {
                        paymentStatus = "unpaid";
                    } else if (newNowMoney.compareTo(order.getFinalAmount()) < 0) {
                        paymentStatus = "partial";
                    } else {
                        paymentStatus = "paid";
                    }

                    if (!paymentStatus.equals(order.getPaymentStatus())) {
                        orderMapper.updatePaymentStatus(orderId, paymentStatus);
                        order.setPaymentStatus(paymentStatus);
                    }
                }

                order.setUpdatedAt(LocalDateTime.now());
                orderMapper.update(order);
            }
        } catch (Exception e) {
            log.error("更新订单退款信息失败，orderId: {}", orderId, e);
        }
    }
}