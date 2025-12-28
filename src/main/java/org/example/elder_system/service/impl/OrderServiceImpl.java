package org.example.elder_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.elder_system.entity.*;
import org.example.elder_system.mapper.*;
import org.example.elder_system.service.OrderService;
import org.example.elder_system.service.dto.*;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final ServiceRequestMapper serviceRequestMapper;
    private final ServiceMapper serviceMapper;
    private final NormalUserMapper normalUserMapper;
    private final StaffMapper staffMapper;
    private final PaymentMapper paymentMapper;

    /**
     * 获取订单详情
     */
    @Override
    public CommonDTO getOrder(Integer orderId) {
        try {
            if (orderId == null) {
                return CommonDTO.error("订单ID不能为空");
            }

            Optional<Order> orderOpt = orderMapper.findById(orderId);
            if (!orderOpt.isPresent()) {
                return CommonDTO.error(404, "订单不存在");
            }

            Order order = orderOpt.get();
            OrderDTO orderDTO = new OrderDTO();
            BeanUtils.copyProperties(order, orderDTO);

            return CommonDTO.success(orderDTO);
        } catch (Exception e) {
            log.error("获取订单详情失败，orderId: {}", orderId, e);
            return CommonDTO.error("获取订单详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户订单列表（分页）
     */
    @Override
    public PageDTO<OrderDTO> getUserOrders(Integer userId, Integer pageNum, Integer pageSize) {
        try {
            if (userId == null) {
                return new PageDTO<>(1, 10, 0L, Collections.emptyList());
            }

            // 获取用户提交的订单
            List<Order> submitOrders = orderMapper.findBySubmitId(userId);

            // 获取用户关联老人的订单
            List<Order> elderOrders = new ArrayList<>();
            List<NormalUser> familyMembers = normalUserMapper.findByFamilyId(userId);
            for (NormalUser member : familyMembers) {
                List<Order> orders = orderMapper.findByElderId(member.getUserId());
                elderOrders.addAll(orders);
            }

            // 合并并去重
            Set<Order> allOrders = new HashSet<>(submitOrders);
            allOrders.addAll(elderOrders);

            // 分页处理
            int start = (pageNum - 1) * pageSize;
            int end = Math.min(start + pageSize, allOrders.size());

            List<OrderDTO> orderDTOs = allOrders.stream()
                    .sorted(Comparator.comparing(Order::getCreateTime).reversed())
                    .skip(start)
                    .limit(pageSize)
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

            return new PageDTO<>(pageNum, pageSize, (long) allOrders.size(), orderDTOs);
        } catch (Exception e) {
            log.error("获取用户订单列表失败，userId: {}", userId, e);
            return new PageDTO<>(1, 10, 0L, Collections.emptyList());
        }
    }

    /**
     * 获取员工订单列表（分页）
     */
    @Override
    public PageDTO<OrderDTO> getStaffOrders(Integer staffId, Integer pageNum, Integer pageSize) {
        try {
            if (staffId == null) {
                return new PageDTO<>(1, 10, 0L, Collections.emptyList());
            }

            List<Order> orders = orderMapper.findByStaffId(staffId);

            // 分页处理
            int start = (pageNum - 1) * pageSize;
            int end = Math.min(start + pageSize, orders.size());

            List<OrderDTO> orderDTOs = orders.stream()
                    .sorted(Comparator.comparing(Order::getCreateTime).reversed())
                    .skip(start)
                    .limit(pageSize)
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

            return new PageDTO<>(pageNum, pageSize, (long) orders.size(), orderDTOs);
        } catch (Exception e) {
            log.error("获取员工订单列表失败，staffId: {}", staffId, e);
            return new PageDTO<>(1, 10, 0L, Collections.emptyList());
        }
    }

    /**
     * 更新订单状态
     */
    @Override
    @Transactional
    public CommonDTO updateOrderStatus(Integer orderId, String status) {
        try {
            if (orderId == null || !StringUtils.hasText(status)) {
                return CommonDTO.error("订单ID和状态不能为空");
            }

            Optional<Order> orderOpt = orderMapper.findById(orderId);
            if (!orderOpt.isPresent()) {
                return CommonDTO.error(404, "订单不存在");
            }

            Order order = orderOpt.get();

            // 验证状态转换逻辑
            if (!isValidStatusTransition(order.getFinishStatus(), status)) {
                return CommonDTO.error("状态转换不合法");
            }

            // 更新订单状态
            int updated = orderMapper.updateFinishStatus(orderId, status);
            if (updated <= 0) {
                return CommonDTO.error("更新订单状态失败");
            }

            // 如果是开始服务或完成服务，更新实际时间
            LocalDateTime now = LocalDateTime.now();
            if ("in_progress".equals(status) && order.getActualStartTime() == null) {
                order.setActualStartTime(now);
            } else if ("completed".equals(status) && order.getActualEndTime() == null) {
                order.setActualEndTime(now);
            }

            order.setFinishStatus(status);
            order.setUpdatedAt(now);
            orderMapper.update(order);

            // 如果是取消订单，需要更新关联的服务请求
            if ("cancelled".equals(status)) {
                updateRelatedRequest(order.getRequestId(), "cancelled");
            }

            return CommonDTO.success("订单状态更新成功");
        } catch (Exception e) {
            log.error("更新订单状态失败，orderId: {}, status: {}", orderId, status, e);
            throw new RuntimeException("更新订单状态失败：" + e.getMessage());
        }
    }

    /**
     * 添加支付记录
     */
    @Override
    @Transactional
    public CommonDTO addPayment(Integer orderId, BigDecimal amount, String paymentMethod) {
        try {
            if (orderId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return CommonDTO.error("订单ID、支付金额和支付方式不能为空且金额必须大于0");
            }

            Optional<Order> orderOpt = orderMapper.findById(orderId);
            if (!orderOpt.isPresent()) {
                return CommonDTO.error(404, "订单不存在");
            }

            Order order = orderOpt.get();

            // 创建支付记录
            Payment payment = new Payment();
            payment.setOrderId(orderId);
            payment.setPayerId(order.getSubmitId());
            payment.setPaymentMethod(paymentMethod);
            payment.setAmount(amount);
            payment.setPaymentStatus("pending");
            payment.setTransactionNo(generateTransactionNo());
            payment.setPaidAt(LocalDateTime.now());
            payment.setCreatedAt(LocalDateTime.now());

            paymentMapper.insert(payment);

            // 更新订单支付信息
            BigDecimal currentNowMoney = order.getNowMoney() != null ? order.getNowMoney() : BigDecimal.ZERO;
            BigDecimal newNowMoney = currentNowMoney.add(amount);

            int updated = orderMapper.addPayment(orderId, amount);
            if (updated <= 0) {
                throw new RuntimeException("更新订单支付金额失败");
            }

            // 更新订单状态
            updatePaymentStatus(order);

            // 如果支付完成，更新支付记录状态
            if ("paid".equals(order.getPaymentStatus())) {
                paymentMapper.updatePaymentStatus(payment.getPaymentId(), "completed", LocalDateTime.now());
            } else if ("partial".equals(order.getPaymentStatus())) {
                paymentMapper.updatePaymentStatus(payment.getPaymentId(), "partial", LocalDateTime.now());
            }

            Map<String, Object> result = new HashMap<>();
            result.put("orderId", orderId);
            result.put("paymentId", payment.getPaymentId());
            result.put("transactionNo", payment.getTransactionNo());
            result.put("nowMoney", newNowMoney);
            result.put("paymentStatus", order.getPaymentStatus());

            return CommonDTO.success("支付记录添加成功", result);
        } catch (Exception e) {
            log.error("添加支付记录失败，orderId: {}, amount: {}", orderId, amount, e);
            throw new RuntimeException("添加支付记录失败：" + e.getMessage());
        }
    }

    /**
     * 获取订单统计信息
     */
    @Override
    public CommonDTO getOrderStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        try {
            List<Order> orders;
            if (startTime != null && endTime != null) {
                orders = orderMapper.findByTimeRange(startTime, endTime);
            } else {
                orders = orderMapper.findAll();
            }

            Map<String, Object> statistics = new HashMap<>();

            // 订单总数
            statistics.put("totalOrders", orders.size());

            // 按状态统计
            Map<String, Long> statusCount = orders.stream()
                    .collect(Collectors.groupingBy(Order::getFinishStatus, Collectors.counting()));
            statistics.put("statusStatistics", statusCount);

            // 按支付状态统计
            Map<String, Long> paymentStatusCount = orders.stream()
                    .collect(Collectors.groupingBy(Order::getPaymentStatus, Collectors.counting()));
            statistics.put("paymentStatusStatistics", paymentStatusCount);

            // 总金额统计
            BigDecimal totalRevenue = orders.stream()
                    .filter(order -> order.getFinalAmount() != null)
                    .map(Order::getFinalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            statistics.put("totalRevenue", totalRevenue);

            // 已支付金额
            BigDecimal paidAmount = orders.stream()
                    .filter(order -> order.getNowMoney() != null)
                    .map(Order::getNowMoney)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            statistics.put("paidAmount", paidAmount);

            // 待支付金额
            BigDecimal pendingAmount = totalRevenue.subtract(paidAmount);
            statistics.put("pendingAmount", pendingAmount);

            // 平均订单金额
            BigDecimal averageOrderAmount = orders.size() > 0 ?
                    totalRevenue.divide(BigDecimal.valueOf(orders.size()), 2, RoundingMode.HALF_UP) :
                    BigDecimal.ZERO;
            statistics.put("averageOrderAmount", averageOrderAmount);

            return CommonDTO.success("统计查询成功", statistics);
        } catch (Exception e) {
            log.error("获取订单统计信息失败", e);
            return CommonDTO.error("获取统计信息失败：" + e.getMessage());
        }
    }

    /**
     * 取消订单
     */
    @Override
    @Transactional
    public CommonDTO cancelOrder(Integer orderId, String reason) {
        try {
            if (orderId == null) {
                return CommonDTO.error("订单ID不能为空");
            }

            Optional<Order> orderOpt = orderMapper.findById(orderId);
            if (!orderOpt.isPresent()) {
                return CommonDTO.error(404, "订单不存在");
            }

            Order order = orderOpt.get();

            // 检查是否可以取消
            if (!canCancelOrder(order)) {
                return CommonDTO.error("订单当前状态不允许取消");
            }

            // 更新订单状态为取消
            int updated = orderMapper.updateFinishStatus(orderId, "cancelled");
            if (updated <= 0) {
                return CommonDTO.error("取消订单失败");
            }

            // 更新订单信息
            order.setFinishStatus("cancelled");
            order.setRemarks("取消原因：" + (reason != null ? reason : "用户取消"));
            order.setUpdatedAt(LocalDateTime.now());
            orderMapper.update(order);

            // 更新关联的服务请求状态
            updateRelatedRequest(order.getRequestId(), "cancelled");

            // 如果有支付记录，可能需要退款
            handleRefundIfNeeded(order);

            return CommonDTO.success("订单取消成功");
        } catch (Exception e) {
            log.error("取消订单失败，orderId: {}, reason: {}", orderId, reason, e);
            throw new RuntimeException("取消订单失败：" + e.getMessage());
        }
    }

    /**
     * 完成订单
     */
    @Override
    @Transactional
    public CommonDTO completeOrder(Integer orderId, String remarks) {
        try {
            if (orderId == null) {
                return CommonDTO.error("订单ID不能为空");
            }

            Optional<Order> orderOpt = orderMapper.findById(orderId);
            if (!orderOpt.isPresent()) {
                return CommonDTO.error(404, "订单不存在");
            }

            Order order = orderOpt.get();

            // 检查是否可以完成订单
            if (!"in_progress".equals(order.getFinishStatus())) {
                return CommonDTO.error("只有进行中的订单才能完成");
            }

            // 检查支付状态
            if (!"paid".equals(order.getPaymentStatus()) && !"partial".equals(order.getPaymentStatus())) {
                return CommonDTO.error("请先完成支付");
            }

            // 更新订单为完成状态
            LocalDateTime now = LocalDateTime.now();
            int updated = orderMapper.updateFinishStatus(orderId, "completed");
            if (updated <= 0) {
                return CommonDTO.error("完成订单失败");
            }

            // 更新订单信息
            order.setFinishStatus("completed");
            order.setActualEndTime(now);
            order.setRemarks(remarks);
            order.setUpdatedAt(now);
            orderMapper.update(order);

            // 更新员工评分（模拟）
            updateStaffRating(order.getStaffId());

            return CommonDTO.success("订单已完成");
        } catch (Exception e) {
            log.error("完成订单失败，orderId: {}", orderId, e);
            throw new RuntimeException("完成订单失败：" + e.getMessage());
        }
    }

    /**
     * 获取指定状态的订单列表
     */
    @Override
    public List<OrderDTO> getOrdersByStatus(String status) {
        try {
            if (!StringUtils.hasText(status)) {
                return Collections.emptyList();
            }

            List<Order> orders = orderMapper.findByFinishStatus(status);
            return orders.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取指定状态订单列表失败，status: {}", status, e);
            return Collections.emptyList();
        }
    }

    /**
     * 搜索订单（带分页）
     */
    @Override
    public PageDTO<OrderDTO> searchOrders(String keyword, String status, LocalDateTime startTime,
                                          LocalDateTime endTime, Integer pageNum, Integer pageSize) {
        try {
            // 获取所有订单
            List<Order> allOrders = orderMapper.findAll();

            // 过滤条件
            List<Order> filteredOrders = allOrders.stream()
                    .filter(order -> {
                        // 状态过滤
                        if (StringUtils.hasText(status) && !status.equals(order.getFinishStatus())) {
                            return false;
                        }

                        // 时间范围过滤
                        if (startTime != null && order.getCreateTime().isBefore(startTime)) {
                            return false;
                        }
                        if (endTime != null && order.getCreateTime().isAfter(endTime)) {
                            return false;
                        }

                        // 关键字搜索（搜索订单描述、地址、备注）
                        if (StringUtils.hasText(keyword)) {
                            String searchKey = keyword.toLowerCase();
                            boolean matchDescription = order.getDescription() != null &&
                                    order.getDescription().toLowerCase().contains(searchKey);
                            boolean matchAddress = order.getAddress() != null &&
                                    order.getAddress().toLowerCase().contains(searchKey);
                            boolean matchRemarks = order.getRemarks() != null &&
                                    order.getRemarks().toLowerCase().contains(searchKey);
                            boolean matchId = order.getOrderId().toString().contains(searchKey);

                            return matchDescription || matchAddress || matchRemarks || matchId;
                        }

                        return true;
                    })
                    .sorted(Comparator.comparing(Order::getCreateTime).reversed())
                    .collect(Collectors.toList());

            // 分页处理
            int start = (pageNum - 1) * pageSize;
            int end = Math.min(start + pageSize, filteredOrders.size());

            List<OrderDTO> orderDTOs = filteredOrders.stream()
                    .skip(start)
                    .limit(pageSize)
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

            return new PageDTO<>(pageNum, pageSize, (long) filteredOrders.size(), orderDTOs);
        } catch (Exception e) {
            log.error("搜索订单失败，keyword: {}, status: {}", keyword, status, e);
            return new PageDTO<>(1, 10, 0L, Collections.emptyList());
        }
    }

    /**
     * 转换Order为OrderDTO
     */
    private OrderDTO convertToDTO(Order order) {
        if (order == null) {
            return null;
        }

        OrderDTO dto = new OrderDTO();
        BeanUtils.copyProperties(order, dto);
        return dto;
    }

    /**
     * 验证状态转换是否合法
     */
    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        // 定义允许的状态转换
        Map<String, List<String>> allowedTransitions = new HashMap<>();
        allowedTransitions.put("not_started", Arrays.asList("deposit_paid", "in_progress", "cancelled"));
        allowedTransitions.put("deposit_paid", Arrays.asList("in_progress", "cancelled"));
        allowedTransitions.put("in_progress", Arrays.asList("completed", "cancelled"));
        allowedTransitions.put("completed", Collections.emptyList());
        allowedTransitions.put("cancelled", Collections.emptyList());

        List<String> allowed = allowedTransitions.get(currentStatus);
        return allowed != null && allowed.contains(newStatus);
    }

    /**
     * 检查订单是否可以取消
     */
    private boolean canCancelOrder(Order order) {
        // 已取消或已完成的订单不能再取消
        if ("cancelled".equals(order.getFinishStatus()) || "completed".equals(order.getFinishStatus())) {
            return false;
        }

        // 如果已经开始服务，需要特殊处理
        if ("in_progress".equals(order.getFinishStatus())) {
            // 检查是否已经开始超过一定时间（例如1小时）
            if (order.getActualStartTime() != null) {
                LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
                return order.getActualStartTime().isAfter(oneHourAgo);
            }
        }

        return true;
    }

    /**
     * 更新支付状态
     */
    private void updatePaymentStatus(Order order) {
        if (order.getFinalAmount() == null || order.getNowMoney() == null) {
            return;
        }

        String newPaymentStatus;
        if (order.getNowMoney().compareTo(BigDecimal.ZERO) == 0) {
            newPaymentStatus = "unpaid";
        } else if (order.getNowMoney().compareTo(order.getFinalAmount()) < 0) {
            newPaymentStatus = "partial";
        } else {
            newPaymentStatus = "paid";
        }

        if (!newPaymentStatus.equals(order.getPaymentStatus())) {
            orderMapper.updatePaymentStatus(order.getOrderId(), newPaymentStatus);
            order.setPaymentStatus(newPaymentStatus);
        }
    }

    /**
     * 更新关联的服务请求
     */
    private void updateRelatedRequest(Integer requestId, String status) {
        if (requestId != null) {
            serviceRequestMapper.updateStatus(requestId, status);
        }
    }

    /**
     * 生成交易流水号
     */
    private String generateTransactionNo() {
        return "PAY" + System.currentTimeMillis() + String.format("%04d", (int) (Math.random() * 10000));
    }

    /**
     * 处理退款（如果需要）
     */
    private void handleRefundIfNeeded(Order order) {
        // 这里可以实现退款逻辑
        // 如果订单有已支付金额，需要创建退款记录
        if (order.getNowMoney() != null && order.getNowMoney().compareTo(BigDecimal.ZERO) > 0) {
            log.info("订单 {} 需要退款，金额：{}", order.getOrderId(), order.getNowMoney());
            // 实际项目中这里会调用支付接口进行退款
        }
    }

    /**
     * 更新员工评分（模拟）
     */
    private void updateStaffRating(Integer staffId) {
        if (staffId != null) {
            // 模拟更新员工评分
            // 实际项目中需要根据订单完成质量等计算新评分
            Optional<Staff> staffOpt = staffMapper.findById(staffId);
            if (staffOpt.isPresent()) {
                Staff staff = staffOpt.get();
                BigDecimal newRating = staff.getRating().add(new BigDecimal("0.1"));
                staffMapper.updateRating(staffId, newRating, staff.getRatingCount() + 1);
            }
        }
    }
}