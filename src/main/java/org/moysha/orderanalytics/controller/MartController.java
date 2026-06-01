package org.moysha.orderanalytics.controller;

import lombok.RequiredArgsConstructor;
import org.moysha.orderanalytics.domain.RevenueByCategory;
import org.moysha.orderanalytics.service.OrderAnalyticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/marts")
@RequiredArgsConstructor
public class MartController {

    private final OrderAnalyticsService orderAnalyticsService;

    @GetMapping("/revenue-by-category")
    public List<RevenueByCategory> getRevenueByCategory() {
        return orderAnalyticsService.getAll();
    }
}
