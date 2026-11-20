package cl.esucar.esucar_backend.dto;

import java.time.LocalDateTime;

public record MaterialDto(
        Integer id,
        String titulo,
        String tipo,
        String idUnidad,
        String resumen,
        boolean tieneArchivo,
        LocalDateTime fechaPublicacion) {
}