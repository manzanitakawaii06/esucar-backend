package cl.esucar.esucar_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NuevoMensajeRequest(
        @NotBlank(message = "La unidad es obligatoria")
        String idUnidad,

        Integer idMaterial,

        @NotBlank(message = "El asunto es obligatorio")
        @Size(max = 150, message = "El asunto debe tener máximo 150 caracteres")
        String asunto,

        @NotBlank(message = "El mensaje es obligatorio")
        @Size(max = 2000, message = "El mensaje debe tener máximo 2000 caracteres")
        String contenido) {
}