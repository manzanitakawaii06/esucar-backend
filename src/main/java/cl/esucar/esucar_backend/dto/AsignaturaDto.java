package cl.esucar.esucar_backend.dto;

import java.util.List;

public record AsignaturaDto(String codigo, String nombre, String docente, List<UnidadDto> unidades) {
}