package com.techservice.backend.service;

import com.techservice.backend.dto.request.CreateServiceRequestDTO;
import com.techservice.backend.dto.request.PublicTrackingResponse;
import com.techservice.backend.dto.request.ServiceRequestResponse;
import com.techservice.backend.dto.request.UpdateServiceRequestStatusDTO;
import com.techservice.backend.entity.ServiceRequest;
import com.techservice.backend.entity.ServiceRequestStatus;
import com.techservice.backend.exception.ResourceNotFoundException;
import com.techservice.backend.repository.ServiceRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ServiceRequestService {

    private static final String TRACKING_PREFIX = "TS-";
    private static final char[] TRACKING_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final DateTimeFormatter DATE_PART = DateTimeFormatter.BASIC_ISO_DATE;
    private final SecureRandom secureRandom = new SecureRandom();

    private final ServiceRequestRepository serviceRequestRepository;

    public ServiceRequestService(ServiceRequestRepository serviceRequestRepository) {
        this.serviceRequestRepository = serviceRequestRepository;
    }

    @Transactional
    public ServiceRequestResponse createPublicRequest(CreateServiceRequestDTO dto) {
        ServiceRequest request = ServiceRequest.builder()
                .trackingCode(generateTrackingCode())
                .customerName(dto.getName().trim())
                .customerEmail(normalizeOptional(dto.getEmail()))
                .customerPhone(normalizeOptional(dto.getPhone()))
                .equipmentType(dto.getEquipmentType().trim())
                .serviceType(dto.getServiceType().trim())
                .details(dto.getDetails().trim())
                .status(ServiceRequestStatus.RECIBIDO)
                .build();

        ServiceRequest saved = serviceRequestRepository.save(request);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PublicTrackingResponse getByTrackingCode(String trackingCode) {
        ServiceRequest request = serviceRequestRepository.findByTrackingCode(trackingCode.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró una solicitud con ese código de seguimiento"));
        return PublicTrackingResponse.builder()
                .trackingCode(request.getTrackingCode())
                .equipmentType(request.getEquipmentType())
                .serviceType(request.getServiceType())
                .status(request.getStatus())
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public List<ServiceRequestResponse> getAll() {
        return serviceRequestRepository.findAll().stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ServiceRequestResponse getById(Long id) {
        ServiceRequest request = serviceRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitud no encontrada"));
        return toResponse(request);
    }

    @Transactional
    public ServiceRequestResponse updateStatus(Long id, UpdateServiceRequestStatusDTO dto) {
        ServiceRequest request = serviceRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitud no encontrada"));
        request.setStatus(dto.getStatus());
        if (dto.getInternalNotes() != null) {
            request.setInternalNotes(dto.getInternalNotes().trim());
        }
        ServiceRequest saved = serviceRequestRepository.save(request);
        return toResponse(saved);
    }

    private String generateTrackingCode() {
        String date = LocalDate.now().format(DATE_PART);
        for (int attempt = 0; attempt < 10; attempt++) {
            String code = TRACKING_PREFIX + date + "-" + randomSuffix(6);
            if (!serviceRequestRepository.existsByTrackingCode(code)) {
                return code;
            }
        }
        return TRACKING_PREFIX + date + "-" + randomSuffix(10);
    }

    private String randomSuffix(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(TRACKING_CHARS[secureRandom.nextInt(TRACKING_CHARS.length)]);
        }
        return sb.toString();
    }

    private String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private ServiceRequestResponse toResponse(ServiceRequest request) {
        return ServiceRequestResponse.builder()
                .id(request.getId())
                .trackingCode(request.getTrackingCode())
                .name(request.getCustomerName())
                .email(request.getCustomerEmail())
                .phone(request.getCustomerPhone())
                .equipmentType(request.getEquipmentType())
                .serviceType(request.getServiceType())
                .details(request.getDetails())
                .status(request.getStatus())
                .internalNotes(request.getInternalNotes())
                .assignedTo(request.getAssignedTo() != null ? request.getAssignedTo().getName() : null)
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
    }
}
