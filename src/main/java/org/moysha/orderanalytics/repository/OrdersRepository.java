package org.moysha.orderanalytics.repository;

import org.moysha.orderanalytics.domain.Order;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;

public interface OrdersRepository extends MongoRepository<Order, UUID> {
}
