package org.moysha.orderanalytics.domain;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RevenueByCategory {
    String category;
    BigDecimal revenue;
    long paidOrderCount;
}
