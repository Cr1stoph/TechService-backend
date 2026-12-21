package com.techservice.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateServiceRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
    private String name;

    @Email(message = "El correo no tiene un formato válido")
    @Size(max = 150, message = "El correo no puede superar los 150 caracteres")
    private String email;

    @Size(max = 30, message = "El teléfono no puede superar los 30 caracteres")
    private String phone;

    @NotBlank(message = "El tipo de equipo es obligatorio")
    @Size(max = 80, message = "El tipo de equipo no puede superar los 80 caracteres")
    private String equipmentType;

    @NotBlank(message = "El servicio requerido es obligatorio")
    @Size(max = 120, message = "El servicio requerido no puede superar los 120 caracteres")
    private String serviceType;

    @NotBlank(message = "El detalle es obligatorio")
    @Size(max = 2000, message = "El detalle no puede superar los 2000 caracteres")
    private String details;
}
