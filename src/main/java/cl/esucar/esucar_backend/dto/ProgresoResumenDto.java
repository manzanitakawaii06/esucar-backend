package cl.esucar.esucar_backend.dto;

import java.util.List;

public record ProgresoResumenDto(
        long totalMateriales,
        long estudiados,
        int porcentaje,
        List<Integer> materialesEstudiados) {
}