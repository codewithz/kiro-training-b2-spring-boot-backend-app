package com.hexaware.inventory.repository;

import com.hexaware.inventory.entity.StockReservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockReservationRepository extends JpaRepository<StockReservation, Long> {

    boolean existsByProductIdAndOrderId(String productId, String orderId);
}
