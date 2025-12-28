package org.example.elder_system.service.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReviewDTO {
    private Integer reviewId;
    private Integer orderId;
    private Integer submitId;
    private Integer staffId;
    private BigDecimal star;
    private String description;
    private List<String> reviewTags;
    private Boolean isAnonymous;
    private String replyByStaff;
    private LocalDateTime replyTime;
    private Boolean isVerified;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
