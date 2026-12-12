package com.monikoshop.service;

import com.monikoshop.dto.ReviewDtos.AdminReview;
import com.monikoshop.dto.ReviewDtos.AdminReviewPage;
import com.monikoshop.dto.ReviewDtos.ReviewPage;
import com.monikoshop.dto.ReviewDtos.ReviewResponse;
import com.monikoshop.dto.ReviewDtos.Summary;
import com.monikoshop.dto.ReviewRequest;
import com.monikoshop.entity.OrderStatus;
import com.monikoshop.entity.Product;
import com.monikoshop.entity.ProductReview;
import com.monikoshop.entity.ReviewStatus;
import com.monikoshop.entity.User;
import com.monikoshop.exception.ApiException;
import com.monikoshop.repository.OrderRepository;
import com.monikoshop.repository.ProductRepository;
import com.monikoshop.repository.ProductReviewRepository;
import com.monikoshop.repository.UserRepository;
import com.monikoshop.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * نظرات و امتیاز محصولات. فقط نظرهای APPROVED در سایت و داده‌ی ساختاریافته‌ی گوگل
 * (aggregateRating / review) استفاده می‌شوند، پس امتیاز الکی/ساختگی ساخته نمی‌شود.
 */
@Service
@RequiredArgsConstructor
public class ReviewService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final List<OrderStatus> PURCHASED_STATUSES =
            List.of(OrderStatus.CONFIRMED, OrderStatus.SHIPPED, OrderStatus.DELIVERED);

    private final ProductReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    // ------------------------------------------------------------------ public

    @Transactional(readOnly = true)
    public ReviewPage list(Long productId, int page, int size) {
        int p = Math.max(0, page);
        int s = Math.min(MAX_PAGE_SIZE, Math.max(1, size));
        Page<ProductReview> result = reviewRepository.findByProduct(productId, ReviewStatus.APPROVED,
                PageRequest.of(p, s, Sort.by(Sort.Direction.DESC, "createdAt", "id")));
        List<ReviewResponse> items = result.getContent().stream().map(ReviewService::toResponse).toList();

        ReviewResponse mine = null;
        Long userId = CurrentUser.id();
        if (userId != null) {
            mine = reviewRepository.findMine(productId, userId).map(ReviewService::toResponse).orElse(null);
        }
        return new ReviewPage(summary(productId), items, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), mine);
    }

    /** خلاصه‌ی امتیاز (فقط نظرات تاییدشده). count = 0 یعنی هنوز امتیازی نیست. */
    @Transactional(readOnly = true)
    public Summary summary(Long productId) {
        ProductReviewRepository.Stats stats = reviewRepository.stats(productId, ReviewStatus.APPROVED);
        Map<String, Long> dist = new LinkedHashMap<>();
        for (int i = 5; i >= 1; i--) {
            dist.put(String.valueOf(i), 0L);
        }
        for (ProductReviewRepository.Bucket b : reviewRepository.distribution(productId, ReviewStatus.APPROVED)) {
            dist.put(String.valueOf(b.getRating()), b.getTotal());
        }
        long count = stats == null ? 0 : stats.getTotal();
        double avg = (stats == null || count == 0 || stats.getAverage() == null) ? 0 : round1(stats.getAverage());
        return new Summary(count, avg, dist);
    }

    /** چند نظر تاییدشده‌ی اخیر برای JSON-LD سمت سرور. */
    @Transactional(readOnly = true)
    public List<ReviewResponse> latestApproved(Long productId, int limit) {
        return reviewRepository.findByProduct(productId, ReviewStatus.APPROVED,
                        PageRequest.of(0, Math.max(1, limit), Sort.by(Sort.Direction.DESC, "createdAt", "id")))
                .getContent().stream().map(ReviewService::toResponse).toList();
    }

    // ------------------------------------------------------------------ user

    /** ثبت یا ویرایش نظر خودم؛ هر بار نیاز به تایید دوباره‌ی مدیر دارد. */
    @Transactional
    public ReviewResponse submit(Long productId, ReviewRequest req) {
        Long userId = CurrentUser.id();
        if (userId == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "برای ثبت نظر ابتدا وارد شوید");
        }
        Product product = productRepository.findById(productId)
                .filter(Product::isActive)
                .orElseThrow(() -> ApiException.notFound("محصول یافت نشد"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "کاربر یافت نشد"));

        boolean verified = orderRepository.hasPurchased(userId, productId, PURCHASED_STATUSES);
        String title = clean(req.getTitle());
        String body = req.getBody().trim();

        ProductReview review = reviewRepository.findMine(productId, userId).orElseGet(() ->
                ProductReview.builder().product(product).user(user).build());
        review.setRating(req.getRating());
        review.setTitle(title);
        review.setBody(body);
        review.setVerifiedPurchase(verified);
        review.setStatus(ReviewStatus.PENDING);
        return toResponse(reviewRepository.save(review));
    }

    @Transactional
    public void deleteMine(Long productId) {
        Long userId = CurrentUser.id();
        if (userId == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "برای حذف نظر ابتدا وارد شوید");
        }
        reviewRepository.findMine(productId, userId).ifPresent(reviewRepository::delete);
    }

    // ------------------------------------------------------------------ admin

    @Transactional(readOnly = true)
    public AdminReviewPage adminList(String status, int page, int size) {
        int p = Math.max(0, page);
        int s = Math.min(MAX_PAGE_SIZE, Math.max(1, size));
        PageRequest pr = PageRequest.of(p, s, Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        Page<ProductReview> result = (status == null || status.isBlank())
                ? reviewRepository.findAllForAdmin(pr)
                : reviewRepository.findByStatusForAdmin(parseStatus(status), pr);
        List<AdminReview> items = result.getContent().stream().map(ReviewService::toAdmin).toList();
        return new AdminReviewPage(items, result.getNumber(), result.getSize(), result.getTotalElements(),
                result.getTotalPages(), reviewRepository.countByStatus(ReviewStatus.PENDING));
    }

    @Transactional
    public AdminReview adminSetStatus(Long id, String status) {
        ProductReview review = reviewRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("نظر یافت نشد"));
        review.setStatus(parseStatus(status));
        ProductReview saved = reviewRepository.save(review);
        return toAdmin(saved);
    }

    @Transactional
    public void adminDelete(Long id) {
        if (!reviewRepository.existsById(id)) {
            throw ApiException.notFound("نظر یافت نشد");
        }
        reviewRepository.deleteById(id);
    }

    // ------------------------------------------------------------------ helpers

    private static ReviewStatus parseStatus(String s) {
        try {
            return ReviewStatus.valueOf(s.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ApiException("وضعیت نامعتبر است");
        }
    }

    private static String clean(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    static double round1(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    /** «سپهر میرزانژاد فرد» → «سپهر م.» ؛ فقط نام کوچک + حرف اول بقیه (حریم خصوصی). */
    public static String displayName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "کاربر مونا بیوتی";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0];
        }
        return parts[0] + " " + parts[1].substring(0, 1) + ".";
    }

    private static ReviewResponse toResponse(ProductReview r) {
        return new ReviewResponse(r.getId(), r.getRating(), r.getTitle(), r.getBody(),
                displayName(r.getUser().getFullName()), r.isVerifiedPurchase(), r.getStatus().name(),
                r.getCreatedAt());
    }

    private static AdminReview toAdmin(ProductReview r) {
        return new AdminReview(r.getId(), r.getProduct().getId(), r.getProduct().getName(),
                r.getUser().getFullName(), r.getUser().contactLabel(), r.getRating(), r.getTitle(), r.getBody(),
                r.getStatus().name(), r.isVerifiedPurchase(), r.getCreatedAt());
    }
}
