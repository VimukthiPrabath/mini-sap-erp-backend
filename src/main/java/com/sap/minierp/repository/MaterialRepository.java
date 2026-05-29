package com.sap.minierp.repository;

import com.sap.minierp.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MaterialRepository extends JpaRepository<Material, Long> {
    Optional<Material> findBySku(String sku); // SKU එකෙන් බඩු සර්ච් කරන්න පාවිච්චි කරනවා
}