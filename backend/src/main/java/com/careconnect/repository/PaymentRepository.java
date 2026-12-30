package com.careconnect.repository;

import com.careconnect.entity.Payment;
import com.careconnect.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByTrip(Trip trip);
}
