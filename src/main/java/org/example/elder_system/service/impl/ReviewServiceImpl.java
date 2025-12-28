package org.example.elder_system.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.elder_system.entity.Review;
import org.example.elder_system.entity.Staff;
import org.example.elder_system.mapper.ReviewMapper;
import org.example.elder_system.mapper.StaffMapper;
import org.example.elder_system.service.ReviewService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.example.elder_system.service.dto.ReviewDTO;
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
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final StaffMapper staffMapper;
    private final ObjectMapper objectMapper;

    /**
     * 创建评价
     */
    @Override
    @Transactional
    public CommonDTO createReview(ReviewDTO reviewDTO) {
        try {
            // 参数验证
            if (reviewDTO == null) {
                return CommonDTO.error("评价信息不能为空");
            }

            if (reviewDTO.getOrderId() == null) {
                return CommonDTO.error("订单ID不能为空");
            }

            if (reviewDTO.getStaffId() == null) {
                return CommonDTO.error("员工ID不能为空");
            }

            if (reviewDTO.getSubmitId() == null) {
                return CommonDTO.error("提交人ID不能为空");
            }

            if (reviewDTO.getStar() == null || reviewDTO.getStar().compareTo(BigDecimal.ZERO) <= 0) {
                return CommonDTO.error("评分必须大于0");
            }

            // 验证评分范围
            if (reviewDTO.getStar().compareTo(new BigDecimal("1")) < 0 ||
                    reviewDTO.getStar().compareTo(new BigDecimal("5")) > 0) {
                return CommonDTO.error("评分必须在1-5分之间");
            }

            // 检查是否已对该订单评价
            Optional<Review> existingReview = reviewMapper.findByOrderId(reviewDTO.getOrderId());
            if (existingReview.isPresent()) {
                return CommonDTO.error("该订单已评价");
            }

            // 检查员工是否存在
            Optional<Staff> staffOpt = staffMapper.findById(reviewDTO.getStaffId());
            if (staffOpt.isEmpty()) {
                return CommonDTO.error(404, "员工不存在");
            }

            // 转换DTO为Entity
            Review review = new Review();
            BeanUtils.copyProperties(reviewDTO, review);

            // 处理标签列表（JSON转换）
            if (reviewDTO.getReviewTags() != null && !reviewDTO.getReviewTags().isEmpty()) {
                try {
                    String tagsJson = objectMapper.writeValueAsString(reviewDTO.getReviewTags());
                    // 注意：Review实体中reviewTags是List<String>类型，需要特殊处理
                    // 这里假设使用JSON存储，实际Mapper实现时需要注意
                } catch (JsonProcessingException e) {
                    log.warn("评价标签JSON转换失败", e);
                }
            }

            // 设置默认值
            if (review.getIsAnonymous() == null) {
                review.setIsAnonymous(false);
            }

            if (review.getIsVerified() == null) {
                review.setIsVerified(false);
            }

            LocalDateTime now = LocalDateTime.now();
            review.setCreatedAt(now);
            review.setUpdatedAt(now);

            // 插入评价
            int result = reviewMapper.insert(review);
            if (result <= 0) {
                return CommonDTO.error("创建评价失败");
            }

            // 更新员工评分
            updateStaffRating(review.getStaffId());

            log.info("创建评价成功，reviewId: {}, orderId: {}, staffId: {}, star: {}",
                    review.getReviewId(), review.getOrderId(), review.getStaffId(), review.getStar());

            ReviewDTO responseDTO = convertToDTO(review);
            return CommonDTO.success("评价创建成功", responseDTO);
        } catch (Exception e) {
            log.error("创建评价失败", e);
            throw new RuntimeException("创建评价失败：" + e.getMessage());
        }
    }

    /**
     * 更新评价
     */
    @Override
    @Transactional
    public CommonDTO updateReview(Integer reviewId, ReviewDTO updateDTO) {
        try {
            // 参数验证
            if (reviewId == null) {
                return CommonDTO.error("评价ID不能为空");
            }

            if (updateDTO == null) {
                return CommonDTO.error("更新信息不能为空");
            }

            // 检查评价是否存在
            Optional<Review> reviewOpt = reviewMapper.findById(reviewId);
            if (reviewOpt.isEmpty()) {
                return CommonDTO.error(404, "评价不存在");
            }

            Review review = reviewOpt.get();

            // 验证评分范围
            if (updateDTO.getStar() != null) {
                if (updateDTO.getStar().compareTo(new BigDecimal("1")) < 0 ||
                        updateDTO.getStar().compareTo(new BigDecimal("5")) > 0) {
                    return CommonDTO.error("评分必须在1-5分之间");
                }
                review.setStar(updateDTO.getStar());
            }

            // 更新描述
            if (StringUtils.hasText(updateDTO.getDescription())) {
                review.setDescription(updateDTO.getDescription());
            }

            // 更新标签
            if (updateDTO.getReviewTags() != null) {
                review.setReviewTags(updateDTO.getReviewTags());
            }

            // 更新匿名状态
            if (updateDTO.getIsAnonymous() != null) {
                review.setIsAnonymous(updateDTO.getIsAnonymous());
            }

            // 更新时间戳
            review.setUpdatedAt(LocalDateTime.now());

            // 执行更新
            int result = reviewMapper.update(review);
            if (result <= 0) {
                return CommonDTO.error("更新评价失败");
            }

            // 如果评分有变化，更新员工评分
            if (updateDTO.getStar() != null) {
                updateStaffRating(review.getStaffId());
            }

            log.info("更新评价成功，reviewId: {}, staffId: {}", reviewId, review.getStaffId());

            ReviewDTO responseDTO = convertToDTO(review);
            return CommonDTO.success("评价更新成功", responseDTO);
        } catch (Exception e) {
            log.error("更新评价失败，reviewId: {}", reviewId, e);
            throw new RuntimeException("更新评价失败：" + e.getMessage());
        }
    }

    /**
     * 回复评价
     */
    @Override
    @Transactional
    public CommonDTO replyToReview(Integer reviewId, String reply) {
        try {
            // 参数验证
            if (reviewId == null) {
                return CommonDTO.error("评价ID不能为空");
            }

            if (!StringUtils.hasText(reply)) {
                return CommonDTO.error("回复内容不能为空");
            }

            // 检查评价是否存在
            Optional<Review> reviewOpt = reviewMapper.findById(reviewId);
            if (reviewOpt.isEmpty()) {
                return CommonDTO.error(404, "评价不存在");
            }

            Review review = reviewOpt.get();

            // 检查是否已回复
            if (StringUtils.hasText(review.getReplyByStaff())) {
                return CommonDTO.error("该评价已回复，不可重复回复");
            }

            // 添加回复
            int result = reviewMapper.addReply(reviewId, reply);
            if (result <= 0) {
                return CommonDTO.error("回复评价失败");
            }

            // 更新实体信息
            review.setReplyByStaff(reply);
            review.setReplyTime(LocalDateTime.now());
            review.setUpdatedAt(LocalDateTime.now());

            log.info("回复评价成功，reviewId: {}, staffId: {}", reviewId, review.getStaffId());

            ReviewDTO responseDTO = convertToDTO(review);
            return CommonDTO.success("回复成功", responseDTO);
        } catch (Exception e) {
            log.error("回复评价失败，reviewId: {}", reviewId, e);
            throw new RuntimeException("回复评价失败：" + e.getMessage());
        }
    }

    /**
     * 获取评价详情
     */
    @Override
    public CommonDTO getReview(Integer reviewId) {
        try {
            if (reviewId == null) {
                return CommonDTO.error("评价ID不能为空");
            }

            Optional<Review> reviewOpt = reviewMapper.findById(reviewId);
            if (reviewOpt.isEmpty()) {
                return CommonDTO.error(404, "评价不存在");
            }

            ReviewDTO reviewDTO = convertToDTO(reviewOpt.get());
            return CommonDTO.success(reviewDTO);
        } catch (Exception e) {
            log.error("获取评价详情失败，reviewId: {}", reviewId, e);
            return CommonDTO.error("获取评价详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取员工的评价列表（分页）
     */
    @Override
    public PageDTO<ReviewDTO> getStaffReviews(Integer staffId, Integer pageNum, Integer pageSize) {
        try {
            // 参数验证
            if (staffId == null) {
                return new PageDTO<>(1, 10, 0L, Collections.emptyList());
            }

            // 验证分页参数
            if (pageNum == null || pageNum <= 0) pageNum = 1;
            if (pageSize == null || pageSize <= 0) pageSize = 10;

            // 检查员工是否存在
            Optional<Staff> staffOpt = staffMapper.findById(staffId);
            if (staffOpt.isEmpty()) {
                return new PageDTO<>(1, 10, 0L, Collections.emptyList());
            }

            List<Review> reviews = reviewMapper.findByStaffId(staffId);

            // 按创建时间倒序排序
            reviews.sort(Comparator.comparing(Review::getCreatedAt).reversed());

            // 分页处理
            int total = reviews.size();
            int startIndex = (pageNum - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, total);

            List<ReviewDTO> pageList;
            if (startIndex >= total) {
                pageList = Collections.emptyList();
            } else {
                pageList = reviews.subList(startIndex, endIndex).stream()
                        .map(this::convertToDTO)
                        .collect(Collectors.toList());
            }

            return new PageDTO<>(pageNum, pageSize, (long) total, pageList);
        } catch (Exception e) {
            log.error("获取员工评价列表失败，staffId: {}", staffId, e);
            return new PageDTO<>(1, 10, 0L, Collections.emptyList());
        }
    }

    /**
     * 获取最近的评价
     */
    @Override
    public List<ReviewDTO> getRecentReviews(Integer count) {
        try {
            if (count == null || count <= 0) {
                count = 10; // 默认获取10条
            }

            if (count > 100) {
                count = 100; // 限制最大数量
            }

            // 获取所有评价
            List<Review> allReviews = reviewMapper.findAll();

            // 按创建时间倒序排序，并限制数量
            return allReviews.stream()
                    .sorted(Comparator.comparing(Review::getCreatedAt).reversed())
                    .limit(count)
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取最近评价失败", e);
            return Collections.emptyList();
        }
    }

    /**
     * 获取员工评分统计
     */
    @Override
    public CommonDTO getStaffRating(Integer staffId) {
        try {
            if (staffId == null) {
                return CommonDTO.error("员工ID不能为空");
            }

            // 检查员工是否存在
            Optional<Staff> staffOpt = staffMapper.findById(staffId);
            if (staffOpt.isEmpty()) {
                return CommonDTO.error(404, "员工不存在");
            }

            Staff staff = staffOpt.get();

            // 获取评价统计信息
            ReviewMapper.ReviewStats stats = reviewMapper.getStaffRatingStats(staffId);
            if (stats == null) {
                return CommonDTO.error("获取评价统计信息失败");
            }

            Map<String, Object> ratingInfo = new HashMap<>();

            // 基本评分信息
            ratingInfo.put("staffId", staffId);
            ratingInfo.put("fullName", staff.getFullName());

            try {
                BigDecimal avgStar = stats.getAvgStar();
                Integer reviewCount = stats.getReviewCount();

                ratingInfo.put("averageRating", avgStar != null ?
                        avgStar.setScale(1, RoundingMode.HALF_UP) : BigDecimal.ZERO);
                ratingInfo.put("reviewCount", reviewCount != null ? reviewCount : 0);

                // 星级分布（需要额外查询，这里先返回基本信息）
                ratingInfo.put("starDistribution", getStarDistribution(staffId));

                // 评分趋势（最近6个月）
                ratingInfo.put("ratingTrend", getRatingTrend(staffId));

            } catch (Exception e) {
                log.error("获取统计信息异常", e);
                ratingInfo.put("averageRating", staff.getRating() != null ?
                        staff.getRating().setScale(1, RoundingMode.HALF_UP) : BigDecimal.ZERO);
                ratingInfo.put("reviewCount", staff.getRatingCount() != null ? staff.getRatingCount() : 0);
            }

            return CommonDTO.success("评分信息获取成功", ratingInfo);
        } catch (Exception e) {
            log.error("获取员工评分失败，staffId: {}", staffId, e);
            return CommonDTO.error("获取员工评分失败：" + e.getMessage());
        }
    }

    /**
     * 验证评价
     */
    @Override
    @Transactional
    public CommonDTO verifyReview(Integer reviewId) {
        try {
            if (reviewId == null) {
                return CommonDTO.error("评价ID不能为空");
            }

            // 检查评价是否存在
            Optional<Review> reviewOpt = reviewMapper.findById(reviewId);
            if (reviewOpt.isEmpty()) {
                return CommonDTO.error(404, "评价不存在");
            }

            Review review = reviewOpt.get();

            // 检查是否已验证
            if (Boolean.TRUE.equals(review.getIsVerified())) {
                return CommonDTO.error("该评价已通过验证");
            }

            // 验证评价
            int result = reviewMapper.verifyReview(reviewId);
            if (result <= 0) {
                return CommonDTO.error("验证评价失败");
            }

            // 更新实体信息
            review.setIsVerified(true);
            review.setUpdatedAt(LocalDateTime.now());

            log.info("验证评价成功，reviewId: {}", reviewId);

            return CommonDTO.success("评价验证成功", null);
        } catch (Exception e) {
            log.error("验证评价失败，reviewId: {}", reviewId, e);
            throw new RuntimeException("验证评价失败：" + e.getMessage());
        }
    }

    /**
     * 获取订单的评价
     */
    @Override
    public List<ReviewDTO> getOrderReviews(Integer orderId) {
        try {
            if (orderId == null) {
                return Collections.emptyList();
            }

            Optional<Review> reviewOpt = reviewMapper.findByOrderId(orderId);
            if (reviewOpt.isPresent()) {
                return Collections.singletonList(convertToDTO(reviewOpt.get()));
            }

            return Collections.emptyList();
        } catch (Exception e) {
            log.error("获取订单评价失败，orderId: {}", orderId, e);
            return Collections.emptyList();
        }
    }

    /**
     * 搜索评价（分页）
     */
    @Override
    public PageDTO<ReviewDTO> searchReviews(String keyword, Integer pageNum, Integer pageSize) {
        try {
            // 验证分页参数
            if (pageNum == null || pageNum <= 0) pageNum = 1;
            if (pageSize == null || pageSize <= 0) pageSize = 10;

            // 获取所有评价
            List<Review> allReviews = reviewMapper.findAll();

            // 过滤条件
            List<Review> filteredReviews = allReviews.stream()
                    .filter(review -> {
                        // 如果关键字为空，返回所有
                        if (!StringUtils.hasText(keyword)) {
                            return true;
                        }

                        String searchKey = keyword.toLowerCase();

                        // 搜索描述
                        boolean matchDescription = review.getDescription() != null &&
                                review.getDescription().toLowerCase().contains(searchKey);

                        // 搜索标签（需要转换）
                        boolean matchTags = false;
                        if (review.getReviewTags() != null) {
                            matchTags = review.getReviewTags().stream()
                                    .anyMatch(tag -> tag != null && tag.toLowerCase().contains(searchKey));
                        }

                        // 搜索回复
                        boolean matchReply = review.getReplyByStaff() != null &&
                                review.getReplyByStaff().toLowerCase().contains(searchKey);

                        // 搜索ID
                        boolean matchId = review.getReviewId().toString().contains(searchKey);

                        return matchDescription || matchTags || matchReply || matchId;
                    })
                    .sorted(Comparator.comparing(Review::getCreatedAt).reversed())
                    .collect(Collectors.toList());

            // 分页处理
            int total = filteredReviews.size();
            int startIndex = (pageNum - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, total);

            List<ReviewDTO> pageList;
            if (startIndex >= total) {
                pageList = Collections.emptyList();
            } else {
                pageList = filteredReviews.subList(startIndex, endIndex).stream()
                        .map(this::convertToDTO)
                        .collect(Collectors.toList());
            }

            return new PageDTO<>(pageNum, pageSize, (long) total, pageList);
        } catch (Exception e) {
            log.error("搜索评价失败，keyword: {}", keyword, e);
            return new PageDTO<>(1, 10, 0L, Collections.emptyList());
        }
    }

    /**
     * 转换Review为ReviewDTO
     */
    private ReviewDTO convertToDTO(Review review) {
        if (review == null) {
            return null;
        }

        ReviewDTO dto = new ReviewDTO();
        BeanUtils.copyProperties(review, dto);

        // 处理JSON字符串转换为List（如果需要）
        // 这里根据具体的Mapper实现可能不需要转换

        return dto;
    }

    /**
     * 更新员工评分
     */
    private void updateStaffRating(Integer staffId) {
        try {
            Optional<Staff> staffOpt = staffMapper.findById(staffId);
            if (staffOpt.isEmpty()) {
                return;
            }

            // 获取该员工的所有评价
            List<Review> reviews = reviewMapper.findByStaffId(staffId);
            if (reviews.isEmpty()) {
                return;
            }

            // 计算平均分
            BigDecimal totalStars = reviews.stream()
                    .filter(r -> r.getStar() != null)
                    .map(Review::getStar)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            int validReviewCount = (int) reviews.stream()
                    .filter(r -> r.getStar() != null)
                    .count();

            if (validReviewCount > 0) {
                BigDecimal averageRating = totalStars.divide(
                        new BigDecimal(validReviewCount), 1, RoundingMode.HALF_UP);

                // 更新员工评分
                staffMapper.updateRating(staffId, averageRating, validReviewCount);

                log.info("更新员工评分成功，staffId: {}, averageRating: {}, reviewCount: {}",
                        staffId, averageRating, validReviewCount);
            }
        } catch (Exception e) {
            log.error("更新员工评分失败，staffId: {}", staffId, e);
        }
    }

    /**
     * 获取星级分布
     */
    private Map<String, Long> getStarDistribution(Integer staffId) {
        try {
            List<Review> reviews = reviewMapper.findByStaffId(staffId);

            // 按星级分组统计
            return reviews.stream()
                    .filter(r -> r.getStar() != null)
                    .collect(Collectors.groupingBy(
                            r -> String.valueOf(r.getStar().intValue()),
                            Collectors.counting()
                    ));
        } catch (Exception e) {
            log.error("获取星级分布失败，staffId: {}", staffId, e);
            return new HashMap<>();
        }
    }

    /**
     * 获取评分趋势
     */
    private List<Map<String, Object>> getRatingTrend(Integer staffId) {
        try {
            List<Review> reviews = reviewMapper.findByStaffId(staffId);

            // 按月份分组，计算平均分
            Map<String, List<Review>> monthlyReviews = reviews.stream()
                    .filter(r -> r.getCreatedAt() != null && r.getStar() != null)
                    .collect(Collectors.groupingBy(
                            r -> r.getCreatedAt().getYear() + "-" +
                                    String.format("%02d", r.getCreatedAt().getMonthValue())
                    ));

            List<Map<String, Object>> trendData = new ArrayList<>();

            for (Map.Entry<String, List<Review>> entry : monthlyReviews.entrySet()) {
                String month = entry.getKey();
                List<Review> monthReviews = entry.getValue();

                BigDecimal monthTotal = monthReviews.stream()
                        .map(Review::getStar)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal monthAvg = monthTotal.divide(
                        new BigDecimal(monthReviews.size()), 1, RoundingMode.HALF_UP);

                Map<String, Object> monthData = new HashMap<>();
                monthData.put("month", month);
                monthData.put("averageRating", monthAvg);
                monthData.put("reviewCount", monthReviews.size());

                trendData.add(monthData);
            }

            // 按月份排序
            trendData.sort(Comparator.comparing(m -> (String) m.get("month")));

            // 只返回最近6个月的数据
            if (trendData.size() > 6) {
                return trendData.subList(trendData.size() - 6, trendData.size());
            }

            return trendData;
        } catch (Exception e) {
            log.error("获取评分趋势失败，staffId: {}", staffId, e);
            return new ArrayList<>();
        }
    }
}