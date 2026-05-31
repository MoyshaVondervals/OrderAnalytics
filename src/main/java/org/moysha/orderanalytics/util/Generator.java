package org.moysha.orderanalytics.util;

import aQute.bnd.annotation.headers.Category;
import lombok.RequiredArgsConstructor;
import org.moysha.orderanalytics.domain.Order;
import org.moysha.orderanalytics.domain.enums.Categories;
import org.moysha.orderanalytics.domain.enums.OrderStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Component
public class Generator {

    private final Random random = new Random();

    public List<Order> generate(int count) {
        List<Order> orders = new LinkedList<>();
        for (int i = 0; i < count; i++) {
            orders.add(generateOrder());
        }
        return orders;
    }

    public Order generateOrder() {
        BigDecimal unitPrice = BigDecimal.valueOf(random.nextLong(100, 100001), 2);
        int quantity = random.nextInt(1, 6);

        return  Order.builder()
                .orderId(UUID.randomUUID())
                .customerId(UUID.randomUUID())
                .createdAt(Instant.now())
                .status(getRandomItem(List.of(OrderStatus.values())))
                .category(getRandomItem(List.of(Categories.values())))
                .productId(getRandomItem(List.of(Categories.values()))+ "-"+random.nextInt(Integer.MAX_VALUE))
                .quantity(quantity)
                .unitPrice(unitPrice)
                .totalAmount(unitPrice.multiply(new BigDecimal(quantity)))
                .build();


    }

    private <T> T getRandomItem(List<T> values){
        return values.get(random.nextInt(values.size()));
    }

}
