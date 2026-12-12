package com.monikoshop.repository;

import com.monikoshop.entity.ProductReview;
import com.monikoshop.entity.ReviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {

    interface Stats {
        long getTotal();

        /** null وقتی نظری نیست */
        Double getAverage();
    }

    interface Bucket {
        int getRating();

        long getTotal();
    }

    @Query(value = "select r from ProductReview r join fetch r.user "
            + "where r.product.id = :productId and r.status = :status",
            countQuery = "select count(r) from ProductReview r "
                    + "where r.product.id = :productId and r.status = :status")
    Page<ProductReview> findByProduct(@Param("productId") Long productId,
                                      @Param("status") ReviewStatus status,
                                      Pageable pageable);

    @Query("select r from ProductReview r join fetch r.user "
            + "where r.product.id = :productId and r.user.id = :userId")
    Optional<ProductReview> findMine(@Param("productId") Long productId, @Param("userId") Long userId);

    @Query("select count(r) as total, avg(r.rating) as average from ProductReview r "
            + "where r.product.id = :productId and r.status = :status")
    Stats stats(@Param("productId") Long productId, @Param("status") ReviewStatus status);

    @Query("select r.rating as rating, count(r) as total from ProductReview r "
            + "where r.product.id = :productId and r.status = :status group by r.rating")
    List<Bucket> distribution(@Param("productId") Long productId, @Param("status") ReviewStatus status);

    // ---- مدیریت ----

    @Query(value = "select r from ProductReview r join fetch r.user join fetch r.product",
            countQuery = "select count(r) from ProductReview r")
    Page<ProductReview> findAllForAdmin(Pageable pageable);

    @Query(value = "select r from ProductReview r join fetch r.user join fetch r.product where r.status = :status",
            countQuery = "select count(r) from ProductReview r where r.status = :status")
    Page<ProductReview> findByStatusForAdmin(@Param("status") ReviewStatus status, Pageable pageable);

    long countByStatus(ReviewStatus status);
}
