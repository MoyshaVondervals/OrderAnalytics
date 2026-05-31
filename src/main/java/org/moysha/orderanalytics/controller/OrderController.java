package org.moysha.orderanalytics.controller;

import lombok.AllArgsConstructor;
import org.moysha.orderanalytics.OrderAnalyticsApplication;
import org.moysha.orderanalytics.domain.dto.GenerateOrdersRequest;

import org.moysha.orderanalytics.domain.Order;

import org.moysha.orderanalytics.service.OrderAnalyticsService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@AllArgsConstructor
public class OrderController {


    private final OrderAnalyticsService orderAnalyticsService;


    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public List<Order> generate(@RequestBody GenerateOrdersRequest request) {
        return orderAnalyticsService.generate(request.getCount());
    }
}
