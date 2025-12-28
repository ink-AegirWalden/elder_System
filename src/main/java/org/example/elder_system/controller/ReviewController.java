package org.example.elder_system.controller;

import lombok.RequiredArgsConstructor;
import org.example.elder_system.service.ReviewService;
import org.example.elder_system.service.dto.CommonDTO;
import org.example.elder_system.service.dto.PageDTO;
import org.example.elder_system.service.dto.ReviewDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ResponseEntity<CommonDTO> createReview(@RequestBody ReviewDTO reviewDTO) {
        return ResponseEntity.ok(reviewService.createReview(reviewDTO));
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<CommonDTO> updateReview(
            @PathVariable Integer reviewId,
            @RequestBody ReviewDTO updateDTO) {
        return ResponseEntity.ok(reviewService.updateReview(reviewId, updateDTO));
    }

    @PostMapping("/{reviewId}/reply")
    public ResponseEntity<CommonDTO> replyToReview(
            @PathVariable Integer reviewId,
            @RequestParam String reply) {
        return ResponseEntity.ok(reviewService.replyToReview(reviewId, reply));
    }

    @GetMapping("/{reviewId}")
    public ResponseEntity<CommonDTO> getReview(@PathVariable Integer reviewId) {
        return ResponseEntity.ok(reviewService.getReview(reviewId));
    }

    @GetMapping("/staff/{staffId}")
    public ResponseEntity<PageDTO<ReviewDTO>> getStaffReviews(
            @PathVariable Integer staffId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(reviewService.getStaffReviews(staffId, pageNum, pageSize));
    }

    @GetMapping("/recent")
    public ResponseEntity<List<ReviewDTO>> getRecentReviews(@RequestParam(defaultValue = "10") Integer count) {
        return ResponseEntity.ok(reviewService.getRecentReviews(count));
    }

    @GetMapping("/staff/{staffId}/rating")
    public ResponseEntity<CommonDTO> getStaffRating(@PathVariable Integer staffId) {
        return ResponseEntity.ok(reviewService.getStaffRating(staffId));
    }

    @PostMapping("/{reviewId}/verify")
    public ResponseEntity<CommonDTO> verifyReview(@PathVariable Integer reviewId) {
        return ResponseEntity.ok(reviewService.verifyReview(reviewId));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<ReviewDTO>> getOrderReviews(@PathVariable Integer orderId) {
        return ResponseEntity.ok(reviewService.getOrderReviews(orderId));
    }

    @GetMapping("/search")
    public ResponseEntity<PageDTO<ReviewDTO>> searchReviews(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(reviewService.searchReviews(keyword, pageNum, pageSize));
    }
}
