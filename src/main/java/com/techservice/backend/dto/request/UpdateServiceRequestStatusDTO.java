package com.techservice.backend.dto.request;

import com.techservice.backend.entity.ServiceRequestStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateServiceRequestStatusDTO {

    @NotNull(message = "El estado es obligatorio")
    private ServiceRequestStatus status;

    @Size(max = 2000, message = "La nota interna no puede superar los 2000 caracteres")
    private String internalNotes;
}
