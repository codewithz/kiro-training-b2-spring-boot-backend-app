package com.hexaware.inventory.repository;

import com.hexaware.inventory.entity.InventoryItem;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryRepository extends JpaRepository<InventoryItem, Long> {

    Optional<InventoryItem> findByProductId(String productId);

    boolean existsByProductId(String productId);
}
