package cl.esucar.esucar_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RespuestaRequest(
        @NotBlank(message = "La respuesta es obligatoria")
        @Size(max = 2000, message = "La respuesta debe tener máximo 2000 caracteres")
        String respuesta) {
}