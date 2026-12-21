package com.techservice.backend.dto.request;

import com.techservice.backend.entity.ServiceRequestStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class PublicTrackingResponse {
    private String trackingCode;
    private String equipmentType;
    private String serviceType;
    private ServiceRequestStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
