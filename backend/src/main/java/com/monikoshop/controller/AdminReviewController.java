package com.monikoshop.controller;

import com.monikoshop.audit.AuditEvent;
import com.monikoshop.audit.AuditService;
import com.monikoshop.dto.ReviewDtos.AdminReview;
import com.monikoshop.dto.ReviewDtos.AdminReviewPage;
import com.monikoshop.dto.ReviewDtos.StatusRequest;
import com.monikoshop.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** مدیریت نظرات (فقط ADMIN؛ مسیر /api/admin/** در SecurityConfig محافظت شده). */
@RestController
@RequestMapping("/api/admin/reviews")
@RequiredArgsConstructor
public class AdminReviewController {

    private final ReviewService reviewService;
    private final AuditService auditService;

    @GetMapping
    public ResponseEntity<AdminReviewPage> list(@RequestParam(required = false) String status,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(reviewService.adminList(status, page, size));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<AdminReview> setStatus(@PathVariable Long id, @RequestBody StatusRequest request) {
        AdminReview updated = reviewService.adminSetStatus(id, request.status());
        auditService.log(AuditEvent.ADMIN_REVIEW_STATUS, "reviewId=" + id + ", status=" + updated.status());
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reviewService.adminDelete(id);
        auditService.log(AuditEvent.ADMIN_REVIEW_DELETE, "reviewId=" + id);
        return ResponseEntity.noContent().build();
    }
}
