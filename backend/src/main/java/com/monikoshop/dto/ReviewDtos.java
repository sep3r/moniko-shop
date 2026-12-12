package com.monikoshop.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** DTOهای نظرات محصول. */
public final class ReviewDtos {

    private ReviewDtos() { }

    /** نظر عمومی (نام نویسنده به‌صورت کوتاه‌شده برای حفظ حریم خصوصی). */
    public record ReviewResponse(
            Long id,
            int rating,
            String title,
            String body,
            String authorName,
            boolean verifiedPurchase,
            String status,
            LocalDateTime createdAt
    ) { }

    /** خلاصه‌ی امتیاز فقط از نظرات تاییدشده. distribution کلیدهای "1".."5" دارد. */
    public record Summary(long count, double average, Map<String, Long> distribution) { }

    /** پاسخ لیست نظرات یک محصول؛ mine فقط برای کاربر واردشده پر می‌شود (در هر وضعیتی). */
    public record ReviewPage(
            Summary summary,
            List<ReviewResponse> items,
            int page,
            int size,
            long totalItems,
            int totalPages,
            ReviewResponse mine
    ) { }

    public record AdminReview(
            Long id,
            Long productId,
            String productName,
            String authorName,
            String authorContact,
            int rating,
            String title,
            String body,
            String status,
            boolean verifiedPurchase,
            LocalDateTime createdAt
    ) { }

    public record AdminReviewPage(
            List<AdminReview> items,
            int page,
            int size,
            long totalItems,
            int totalPages,
            long pendingCount
    ) { }

    public record StatusRequest(String status) { }
}
