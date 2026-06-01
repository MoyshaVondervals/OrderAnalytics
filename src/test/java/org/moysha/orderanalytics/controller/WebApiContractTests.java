package org.moysha.orderanalytics.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.moysha.orderanalytics.exceptions.ApiExceptionHandler;
import org.moysha.orderanalytics.repository.AnalyticsRepository;
import org.moysha.orderanalytics.repository.OrdersRepository;
import org.moysha.orderanalytics.service.OrderAnalyticsService;
import org.moysha.orderanalytics.util.Generator;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.mock;

class WebApiContractTests {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        OrdersRepository ordersRepository = mock(OrdersRepository.class);
        AnalyticsRepository analyticsRepository = mock(AnalyticsRepository.class);
        when(ordersRepository.findAll()).thenReturn(List.of());
        when(analyticsRepository.findRevenueByCategory()).thenReturn(List.of());

        OrderAnalyticsService service = new OrderAnalyticsService(
                new Generator(),
                ordersRepository,
                analyticsRepository
        );

        mockMvc = MockMvcBuilders
                .standaloneSetup(
                        new OrderController(service),
                        new EtlController(service),
                        new MartController(service)
                )
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void generateOrdersReturnsCreated() throws Exception {
        mockMvc.perform(post("/api/orders/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"count":100}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void runEtlReturnsCompletedRun() throws Exception {
        mockMvc.perform(post("/api/etl/runs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.extractedCount").value(0))
                .andExpect(jsonPath("$.paidCount").value(0));
    }

    @Test
    void getRevenueMartReturnsRows() throws Exception {
        mockMvc.perform(get("/api/marts/revenue-by-category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void generateOrdersRejectsInvalidCount() throws Exception {
        mockMvc.perform(post("/api/orders/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"count":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_ARGUMENT"));
    }
}
