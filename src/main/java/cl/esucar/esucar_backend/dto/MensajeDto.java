package cl.esucar.esucar_backend.dto;

import java.time.LocalDateTime;

public record MensajeDto(
        Integer id,
        String emisor,
        String receptor,
        String idUnidad,
        Integer idMaterial,
        String asunto,
        String contenido,
        LocalDateTime fechaHora,
        boolean respondido,
        String respuesta,
        LocalDateTime fechaRespuesta) {
}