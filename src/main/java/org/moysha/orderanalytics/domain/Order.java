package org.moysha.orderanalytics.domain;

import lombok.Builder;
import lombok.Data;
import org.moysha.orderanalytics.domain.enums.Categories;
import org.moysha.orderanalytics.domain.enums.OrderStatus;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@Document(collection = "orders")
public class Order {
    @Id
    UUID orderId;
    UUID customerId;
    Instant createdAt;
    OrderStatus status;
    Categories category;
    String productId;
    int quantity;
    BigDecimal unitPrice;
    BigDecimal totalAmount;
}
