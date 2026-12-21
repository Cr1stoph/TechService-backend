package com.techservice.backend.controller;

import com.techservice.backend.dto.request.CreateServiceRequestDTO;
import com.techservice.backend.dto.request.PublicTrackingResponse;
import com.techservice.backend.dto.request.ServiceRequestResponse;
import com.techservice.backend.service.ServiceRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/solicitudes")
public class PublicServiceRequestController {

    private final ServiceRequestService serviceRequestService;

    public PublicServiceRequestController(ServiceRequestService serviceRequestService) {
        this.serviceRequestService = serviceRequestService;
    }

    @PostMapping
    public ResponseEntity<ServiceRequestResponse> create(@Valid @RequestBody CreateServiceRequestDTO request) {
        ServiceRequestResponse created = serviceRequestService.createPublicRequest(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{trackingCode}")
    public ResponseEntity<PublicTrackingResponse> track(@PathVariable String trackingCode) {
        return ResponseEntity.ok(serviceRequestService.getByTrackingCode(trackingCode));
    }
}
