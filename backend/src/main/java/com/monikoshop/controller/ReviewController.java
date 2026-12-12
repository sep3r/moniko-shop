package com.monikoshop.controller;

import com.monikoshop.audit.AuditEvent;
import com.monikoshop.audit.AuditService;
import com.monikoshop.dto.ReviewDtos.ReviewPage;
import com.monikoshop.dto.ReviewDtos.ReviewResponse;
import com.monikoshop.dto.ReviewRequest;
import com.monikoshop.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** نظرات محصول: خواندن عمومی، ثبت/حذف نظر خود فقط برای کاربر واردشده. */
@RestController
@RequestMapping("/api/products/{productId}/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final AuditService auditService;

    @GetMapping
    public ResponseEntity<ReviewPage> list(@PathVariable Long productId,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reviewService.list(productId, page, size));
    }

    @PostMapping
    public ResponseEntity<ReviewResponse> submit(@PathVariable Long productId,
                                                 @Valid @RequestBody ReviewRequest request) {
        ReviewResponse saved = reviewService.submit(productId, request);
        auditService.log(AuditEvent.REVIEW_SUBMITTED, "productId=" + productId + ", reviewId=" + saved.id());
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/mine")
    public ResponseEntity<Void> deleteMine(@PathVariable Long productId) {
        reviewService.deleteMine(productId);
        return ResponseEntity.noContent().build();
    }
}
