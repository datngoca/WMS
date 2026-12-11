package com.datngoc.wms.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.datngoc.wms.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderCode(String orderCode);

    List<Order> findByUser_IdOrderByCreatedAtDesc(Long userId);

    @Query("""
            SELECT o FROM Order o
            WHERE o.customer.id = :customerId
               OR (:phone IS NOT NULL AND :phone <> '' AND o.customerPhone = :phone)
            ORDER BY o.createdAt DESC
            """)
    List<Order> findOrdersForCustomer(@Param("customerId") Long customerId, @Param("phone") String phone);

    @Query("""
            SELECT COUNT(o) FROM Order o
            WHERE (o.customer.id = :customerId OR (:phone IS NOT NULL AND :phone <> '' AND o.customerPhone = :phone))
              AND o.status <> com.datngoc.wms.entity.OrderStatus.CANCELLED
            """)
    long countValidOrdersForCustomer(@Param("customerId") Long customerId, @Param("phone") String phone);

    @Query("""
            SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o
            WHERE (o.customer.id = :customerId OR (:phone IS NOT NULL AND :phone <> '' AND o.customerPhone = :phone))
              AND o.status <> com.datngoc.wms.entity.OrderStatus.CANCELLED
            """)
    BigDecimal sumValidSpentForCustomer(@Param("customerId") Long customerId, @Param("phone") String phone);
}

