package org.example.elder_system.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Review {
    private Integer reviewId;
    private Integer orderId;
    private Integer submitId;
    private Integer staffId;
    private BigDecimal star;
    private String description;
    private List<String> reviewTags; // JSON数组
    private Boolean isAnonymous;
    private String replyByStaff;
    private LocalDateTime replyTime;
    private Boolean isVerified;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}