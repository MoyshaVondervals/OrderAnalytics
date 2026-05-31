package org.moysha.orderanalytics.service;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;

import org.moysha.orderanalytics.domain.EtlRun;
import org.moysha.orderanalytics.domain.Order;
import org.moysha.orderanalytics.domain.RevenueByCategory;
import org.moysha.orderanalytics.exceptions.ProjectNotImplementedException;
import org.moysha.orderanalytics.repository.OrdersRepository;
import org.moysha.orderanalytics.util.Generator;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class OrderAnalyticsService {

    private final Generator generator;

    private final int MAX_BATCH_SIZE = 10000;
    private final OrdersRepository ordersRepository;

    public List<Order> generate(int count) {

        if (count <= 0 || count > MAX_BATCH_SIZE) {
            throw new IllegalArgumentException("Invalid count value: " + count);
        }

        List<Order> orders = generator.generate(count);
        ordersRepository.saveAll(orders);



        return orders;
    }

    public EtlRun run() {

        throw new ProjectNotImplementedException();
    }

    public EtlRun getById(UUID runId) {

        throw new ProjectNotImplementedException();
    }

    public List<RevenueByCategory> getAll() {

        throw new ProjectNotImplementedException();
    }
}
