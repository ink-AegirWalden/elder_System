package org.example.elder_system.service;

import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.example.elder_system.service.dto.ReviewDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ReviewService {

    CommonDTO createReview(ReviewDTO reviewDTO);
    CommonDTO updateReview(Integer reviewId, ReviewDTO updateDTO);
    CommonDTO replyToReview(Integer reviewId, String reply);
    CommonDTO getReview(Integer reviewId);
    PageDTO<ReviewDTO> getStaffReviews(Integer staffId, Integer pageNum, Integer pageSize);
    List<ReviewDTO> getRecentReviews(Integer count);
    CommonDTO getStaffRating(Integer staffId);
    CommonDTO verifyReview(Integer reviewId);
    List<ReviewDTO> getOrderReviews(Integer orderId);
    PageDTO<ReviewDTO> searchReviews(String keyword, Integer pageNum, Integer pageSize);
}