package com.klu.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klu.entity.Settlement;
import com.klu.repository.SettlementRepository;

@RestController
@RequestMapping("/api/settlements")
public class SettlementController {

    private final SettlementRepository settlementRepository;

    public SettlementController(SettlementRepository settlementRepository) {
        this.settlementRepository = settlementRepository;
    }

    // Get all settlements
    @GetMapping
    public List<Settlement> getAllSettlements() {
        return settlementRepository.findAll();
    }

    // Get settlement by ID
    @GetMapping("/{id}")
    public ResponseEntity<Settlement> getSettlementById(
            @PathVariable Long id) {

        return settlementRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Create settlement
    @PostMapping
    public Settlement createSettlement(
            @RequestBody Settlement settlement) {

        if (settlement.getStatus() == null ||
            settlement.getStatus().isBlank()) {

            settlement.setStatus("PENDING");
        }

        return settlementRepository.save(settlement);
    }

    // Update settlement
    @PutMapping("/{id}")
    public ResponseEntity<Settlement> updateSettlement(
            @PathVariable Long id,
            @RequestBody Settlement updatedSettlement) {

        return settlementRepository.findById(id)
                .map(existingSettlement -> {

                    existingSettlement.setClaimId(
                            updatedSettlement.getClaimId());

                    existingSettlement.setCustomerId(
                            updatedSettlement.getCustomerId());

                    existingSettlement.setSettlementAmount(
                            updatedSettlement.getSettlementAmount());

                    existingSettlement.setSettlementDate(
                            updatedSettlement.getSettlementDate());

                    existingSettlement.setPaymentMethod(
                            updatedSettlement.getPaymentMethod());

                    existingSettlement.setStatus(
                            updatedSettlement.getStatus());

                    return ResponseEntity.ok(
                            settlementRepository.save(existingSettlement));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Delete settlement
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSettlement(
            @PathVariable Long id) {

        if (!settlementRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        settlementRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}