package org.moysha.orderanalytics.repository;

import org.moysha.orderanalytics.domain.Order;
import org.moysha.orderanalytics.domain.RevenueByCategory;

import java.util.List;

public interface AnalyticsRepository {

    void replaceRaw(List<Order> orders);

    void replacePaid(List<Order> paidOrders);

    void replaceRevenueByCategory(List<RevenueByCategory> rows);

    List<RevenueByCategory> findRevenueByCategory();
}
