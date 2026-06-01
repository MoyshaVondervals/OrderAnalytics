package org.moysha.orderanalytics.domain;

import org.junit.jupiter.api.Test;
import org.moysha.orderanalytics.domain.enums.Categories;
import org.moysha.orderanalytics.domain.enums.EtlRunStatus;
import org.moysha.orderanalytics.domain.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class DomainModelTests {

    @Test
    void createsOrder() {
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-05-30T10:00:00Z");

        Order order = Order.builder()
                .orderId(orderId)
                .customerId(customerId)
                .createdAt(createdAt)
                .status(OrderStatus.PAID)
                .category(Categories.BOOKS)
                .productId("book-1")
                .quantity(2)
                .unitPrice(new BigDecimal("12.50"))
                .totalAmount(new BigDecimal("25.00"))
                .build();

        assertThat(order.getOrderId()).isEqualTo(orderId);
        assertThat(order.getCustomerId()).isEqualTo(customerId);
        assertThat(order.getCreatedAt()).isEqualTo(createdAt);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("25.00");
    }

    @Test
    void exposesExpectedStatuses() {
        assertThat(OrderStatus.values())
                .containsExactly(OrderStatus.CREATED, OrderStatus.PAID, OrderStatus.CANCELLED);
        assertThat(EtlRunStatus.values())
                .containsExactly(EtlRunStatus.CREATED, EtlRunStatus.RUNNING,
                        EtlRunStatus.COMPLETED, EtlRunStatus.FAILED);
    }
}
