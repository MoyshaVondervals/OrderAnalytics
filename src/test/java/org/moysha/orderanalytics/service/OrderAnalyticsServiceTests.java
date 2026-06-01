package org.moysha.orderanalytics.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.moysha.orderanalytics.domain.EtlRun;
import org.moysha.orderanalytics.domain.Order;
import org.moysha.orderanalytics.domain.RevenueByCategory;
import org.moysha.orderanalytics.domain.enums.Categories;
import org.moysha.orderanalytics.domain.enums.EtlRunStatus;
import org.moysha.orderanalytics.domain.enums.OrderStatus;
import org.moysha.orderanalytics.repository.AnalyticsRepository;
import org.moysha.orderanalytics.repository.OrdersRepository;
import org.moysha.orderanalytics.util.Generator;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderAnalyticsServiceTests {

    @Test
    @SuppressWarnings("unchecked")
    void runWritesRawPaidAndRevenueLayers() {
        OrdersRepository ordersRepository = mock(OrdersRepository.class);
        AnalyticsRepository analyticsRepository = mock(AnalyticsRepository.class);
        OrderAnalyticsService service = new OrderAnalyticsService(
                new Generator(),
                ordersRepository,
                analyticsRepository
        );
        List<Order> orders = List.of(
                order(OrderStatus.PAID, Categories.BOOKS, "10.00"),
                order(OrderStatus.PAID, Categories.BOOKS, "15.00"),
                order(OrderStatus.CANCELLED, Categories.SPORT, "99.00")
        );
        when(ordersRepository.findAll()).thenReturn(orders);

        EtlRun run = service.run();

        assertThat(run.getStatus()).isEqualTo(EtlRunStatus.COMPLETED);
        assertThat(run.getExtractedCount()).isEqualTo(3);
        assertThat(run.getPaidCount()).isEqualTo(2);
        verify(analyticsRepository).replaceRaw(orders);

        ArgumentCaptor<List<Order>> paidCaptor = ArgumentCaptor.forClass(List.class);
        verify(analyticsRepository).replacePaid(paidCaptor.capture());
        assertThat(paidCaptor.getValue())
                .extracting(Order::getStatus)
                .containsOnly(OrderStatus.PAID);

        ArgumentCaptor<List<RevenueByCategory>> revenueCaptor = ArgumentCaptor.forClass(List.class);
        verify(analyticsRepository).replaceRevenueByCategory(revenueCaptor.capture());
        assertThat(revenueCaptor.getValue()).singleElement().satisfies(row -> {
            assertThat(row.getCategory()).isEqualTo("BOOKS");
            assertThat(row.getPaidOrderCount()).isEqualTo(2);
            assertThat(row.getRevenue()).isEqualByComparingTo("25.00");
        });
    }

    private Order order(OrderStatus status, Categories category, String totalAmount) {
        return Order.builder()
                .status(status)
                .category(category)
                .totalAmount(new BigDecimal(totalAmount))
                .build();
    }
}
