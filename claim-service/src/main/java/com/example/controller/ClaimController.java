package com.example.controller;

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

import com.example.entity.Claim;
import com.example.repository.ClaimRepository;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimRepository claimRepository;

    public ClaimController(ClaimRepository claimRepository) {
        this.claimRepository = claimRepository;
    }

    @GetMapping
    public List<Claim> getAllClaims() {
        return claimRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Claim> getClaimById(@PathVariable Long id) {

        return claimRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Claim createClaim(@RequestBody Claim claim) {

        if (claim.getStatus() == null || claim.getStatus().isBlank()) {
            claim.setStatus("PENDING");
        }

        return claimRepository.save(claim);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Claim> updateClaim(
            @PathVariable Long id,
            @RequestBody Claim updatedClaim) {

        return claimRepository.findById(id)
                .map(existingClaim -> {

                    existingClaim.setCustomerId(updatedClaim.getCustomerId());
                    existingClaim.setPolicyId(updatedClaim.getPolicyId());
                    existingClaim.setClaimType(updatedClaim.getClaimType());
                    existingClaim.setClaimAmount(updatedClaim.getClaimAmount());
                    existingClaim.setDescription(updatedClaim.getDescription());
                    existingClaim.setStatus(updatedClaim.getStatus());

                    return ResponseEntity.ok(
                            claimRepository.save(existingClaim)
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClaim(@PathVariable Long id) {

        if (!claimRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        claimRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}