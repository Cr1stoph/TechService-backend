package com.techservice.backend.repository;

import com.techservice.backend.entity.ServiceRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {
    Optional<ServiceRequest> findByTrackingCode(String trackingCode);
    boolean existsByTrackingCode(String trackingCode);
}
