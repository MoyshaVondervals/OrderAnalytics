package org.moysha.orderanalytics.controller;

import lombok.RequiredArgsConstructor;
import org.moysha.orderanalytics.domain.EtlRun;
import org.moysha.orderanalytics.service.OrderAnalyticsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/etl/runs")
@RequiredArgsConstructor
public class EtlController {

    private final OrderAnalyticsService orderAnalyticsService;

    @PostMapping
    public EtlRun run() {
        return orderAnalyticsService.run();
    }
}
