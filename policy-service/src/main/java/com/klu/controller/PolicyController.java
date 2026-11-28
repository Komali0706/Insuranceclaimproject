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

import com.klu.entity.Policy;
import com.klu.repository.PolicyRepository;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    private final PolicyRepository policyRepository;

    public PolicyController(PolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    @GetMapping
    public List<Policy> getAllPolicies() {
        return policyRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Policy> getPolicyById(@PathVariable Long id) {

        return policyRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Policy createPolicy(@RequestBody Policy policy) {

        if (policy.getStatus() == null || policy.getStatus().isBlank()) {
            policy.setStatus("ACTIVE");
        }

        return policyRepository.save(policy);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Policy> updatePolicy(
            @PathVariable Long id,
            @RequestBody Policy updatedPolicy) {

        return policyRepository.findById(id)
                .map(existingPolicy -> {

                    existingPolicy.setCustomerId(
                            updatedPolicy.getCustomerId());

                    existingPolicy.setPolicyNumber(
                            updatedPolicy.getPolicyNumber());

                    existingPolicy.setPolicyType(
                            updatedPolicy.getPolicyType());

                    existingPolicy.setPremiumAmount(
                            updatedPolicy.getPremiumAmount());

                    existingPolicy.setCoverageAmount(
                            updatedPolicy.getCoverageAmount());

                    existingPolicy.setStartDate(
                            updatedPolicy.getStartDate());

                    existingPolicy.setEndDate(
                            updatedPolicy.getEndDate());

                    existingPolicy.setStatus(
                            updatedPolicy.getStatus());

                    return ResponseEntity.ok(
                            policyRepository.save(existingPolicy));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePolicy(@PathVariable Long id) {

        if (!policyRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        policyRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}