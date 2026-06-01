package org.moysha.orderanalytics.service;

import lombok.AllArgsConstructor;

import org.moysha.orderanalytics.domain.EtlRun;
import org.moysha.orderanalytics.domain.Order;
import org.moysha.orderanalytics.domain.RevenueByCategory;
import org.moysha.orderanalytics.domain.enums.EtlRunStatus;
import org.moysha.orderanalytics.domain.enums.OrderStatus;
import org.moysha.orderanalytics.exceptions.ProjectNotImplementedException;
import org.moysha.orderanalytics.repository.AnalyticsRepository;
import org.moysha.orderanalytics.repository.OrdersRepository;
import org.moysha.orderanalytics.util.Generator;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class OrderAnalyticsService {

    private final Generator generator;

    private static final int MAX_BATCH_SIZE = 10000;
    private final OrdersRepository ordersRepository;
    private final AnalyticsRepository analyticsRepository;

    public List<Order> generate(int count) {

        if (count <= 0 || count > MAX_BATCH_SIZE) {
            throw new IllegalArgumentException("Invalid count value: " + count);
        }

        List<Order> orders = generator.generate(count);
        ordersRepository.saveAll(orders);



        return orders;
    }

    public EtlRun run() {
        EtlRun run = EtlRun.builder()
                .runId(UUID.randomUUID())
                .status(EtlRunStatus.RUNNING)
                .startedAt(Instant.now())
                .build();

        try {
            List<Order> orders = ordersRepository.findAll();

            List<Order> paidOrders = orders.stream().filter(order -> order.getStatus() == OrderStatus.PAID).toList();
            List<RevenueByCategory> revenueByCategories = aggregateRevenue(paidOrders);

            analyticsRepository.replaceRaw(orders);
            analyticsRepository.replacePaid(paidOrders);
            analyticsRepository.replaceRevenueByCategory(revenueByCategories);

            run.setExtractedCount(orders.size());
            run.setPaidCount(paidOrders.size());
            run.setStatus(EtlRunStatus.COMPLETED);
            run.setCompletedAt(Instant.now());
            return run;

        }
        catch (Exception e) {
            run.setStatus(EtlRunStatus.FAILED);
            run.setCompletedAt(Instant.now());
            run.setErrorMessage(e.getMessage());
            return run;

        }

    }

    private List<RevenueByCategory> aggregateRevenue(List<Order> paidOrders) {
        return paidOrders.stream()
                .collect(Collectors.groupingBy(Order::getCategory))
                .entrySet()
                .stream()
                .map(entry -> {
                    RevenueByCategory row = new RevenueByCategory();
                    row.setCategory(entry.getKey().name());
                    row.setPaidOrderCount(entry.getValue().size());
                    row.setRevenue(entry.getValue().stream()
                            .map(Order::getTotalAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add));
                    return row;
                })
                .toList();
    }

    public EtlRun getById(UUID runId) {
        throw new ProjectNotImplementedException();
    }

    public List<RevenueByCategory> getAll() {
        return analyticsRepository.findRevenueByCategory();
    }
}
