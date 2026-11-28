package com.klu.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.klu.entity.Claim;
import com.klu.repository.ClaimRepository;

@RestController
@RequestMapping("/api/claims")
@CrossOrigin(origins = "*")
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
    public ResponseEntity<Claim> createClaim(
            @RequestBody Claim claim) {

        if (claim.getStatus() == null ||
            claim.getStatus().isBlank()) {

            claim.setStatus("PENDING");
        }

        Claim savedClaim = claimRepository.save(claim);

        return ResponseEntity.ok(savedClaim);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Claim> updateClaim(
            @PathVariable Long id,
            @RequestBody Claim claim) {

        return claimRepository.findById(id)
                .map(existingClaim -> {

                    existingClaim.setCustomerId(
                            claim.getCustomerId());

                    existingClaim.setPolicyId(
                            claim.getPolicyId());

                    existingClaim.setClaimType(
                            claim.getClaimType());

                    existingClaim.setClaimAmount(
                            claim.getClaimAmount());

                    existingClaim.setDescription(
                            claim.getDescription());

                    existingClaim.setStatus(
                            claim.getStatus());

                    return ResponseEntity.ok(
                            claimRepository.save(existingClaim));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteClaim(
            @PathVariable Long id) {

        if (!claimRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        claimRepository.deleteById(id);

        return ResponseEntity.ok(
                "Claim deleted successfully");
    }
}