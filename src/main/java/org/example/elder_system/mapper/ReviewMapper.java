// ReviewMapper.java
package org.example.elder_system.mapper;


import org.example.elder_system.entity.Review;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewMapper extends BaseMapper<Review, Integer> {

    Optional<Review> findByOrderId(Integer orderId);

    List<Review> findBySubmitId(Integer submitId);

    List<Review> findByStaffId(Integer staffId);

    List<Review> findByAnonymousStatus(Boolean isAnonymous);

    List<Review> findByVerifiedStatus(Boolean isVerified);

    ReviewStats getStaffRatingStats(Integer staffId);

    int addReply(Integer reviewId, String replyByStaff);

    int verifyReview(Integer reviewId);

    interface ReviewStats {
        BigDecimal getAvgStar() throws SQLException;
        Integer getReviewCount() throws SQLException;
    }
}