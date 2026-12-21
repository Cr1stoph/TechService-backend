package com.techservice.backend.dto.request;

import com.techservice.backend.entity.ServiceRequestStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ServiceRequestResponse {
    private Long id;
    private String trackingCode;
    private String name;
    private String email;
    private String phone;
    private String equipmentType;
    private String serviceType;
    private String details;
    private ServiceRequestStatus status;
    private String internalNotes;
    private String assignedTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
