package com.techservice.backend.controller;

import com.techservice.backend.dto.request.ServiceRequestResponse;
import com.techservice.backend.dto.request.UpdateServiceRequestStatusDTO;
import com.techservice.backend.service.ServiceRequestService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/solicitudes")
public class ServiceRequestController {

    private final ServiceRequestService serviceRequestService;

    public ServiceRequestController(ServiceRequestService serviceRequestService) {
        this.serviceRequestService = serviceRequestService;
    }

    @GetMapping
    public ResponseEntity<List<ServiceRequestResponse>> list() {
        return ResponseEntity.ok(serviceRequestService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceRequestResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(serviceRequestService.getById(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ServiceRequestResponse> updateStatus(@PathVariable Long id,
                                                               @Valid @RequestBody UpdateServiceRequestStatusDTO request) {
        return ResponseEntity.ok(serviceRequestService.updateStatus(id, request));
    }
}
