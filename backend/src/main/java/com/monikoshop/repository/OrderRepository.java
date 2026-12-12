package com.monikoshop.repository;

import com.monikoshop.entity.Order;
import com.monikoshop.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Order> findAllByOrderByCreatedAtDesc();
    long countByUserIdAndStatus(Long userId, OrderStatus status);

    /** آیا کاربر این کالا را در سفارشی با یکی از وضعیت‌های داده‌شده داشته است؟ (برچسب «خریدار») */
    @org.springframework.data.jpa.repository.Query(
            "select case when count(oi) > 0 then true else false end from OrderItem oi "
                    + "where oi.order.user.id = :userId and oi.product.id = :productId "
                    + "and oi.order.status in :statuses")
    boolean hasPurchased(@org.springframework.data.repository.query.Param("userId") Long userId,
                         @org.springframework.data.repository.query.Param("productId") Long productId,
                         @org.springframework.data.repository.query.Param("statuses") java.util.Collection<OrderStatus> statuses);
}
