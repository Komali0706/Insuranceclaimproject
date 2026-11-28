package com.klu.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

}