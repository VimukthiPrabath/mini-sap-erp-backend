package com.sap.minierp.repository;

import com.sap.minierp.entity.Inventory;
import com.sap.minierp.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByMaterial(Material material); // Material එකට අදාල ස්ටොක් එක ගන්න
}