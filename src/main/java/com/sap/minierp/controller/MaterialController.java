package com.sap.minierp.controller;

import com.sap.minierp.entity.Inventory;
import com.sap.minierp.entity.Material;
import com.sap.minierp.repository.InventoryRepository;
import com.sap.minierp.repository.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class MaterialController {

    private final MaterialRepository materialRepository;
    private final InventoryRepository inventoryRepository;

    @PostMapping
    @Transactional // බඩුව දාද්දී ස්ටොක් රෙකෝඩ් එකත් එකටම හැදෙන්න ඕන නිසා
    public ResponseEntity<Material> createMaterial(@RequestBody Material material, @RequestParam Integer initialStock) {
        // 1. Material එක සේව් කරනවා
        Material savedMaterial = materialRepository.save(material);

        // 2. ඒ Material එකට අදාල ආරම්භක තොගය (Inventory) හදනවා
        Inventory inventory = new Inventory();
        inventory.setMaterial(savedMaterial);
        inventory.setQuantityOnHand(initialStock);
        inventoryRepository.save(inventory);

        return ResponseEntity.ok(savedMaterial);
    }
}