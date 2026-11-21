package cl.esucar.esucar_backend.controller;

import cl.esucar.esucar_backend.dto.ProgresoResumenDto;
import cl.esucar.esucar_backend.model.Progreso;
import cl.esucar.esucar_backend.model.ProgresoId;
import cl.esucar.esucar_backend.repository.MaterialRepository;
import cl.esucar.esucar_backend.repository.ProgresoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/progreso")
public class ProgresoController {

    private final ProgresoRepository progresoRepository;
    private final MaterialRepository materialRepository;

    public ProgresoController(ProgresoRepository progresoRepository,
                              MaterialRepository materialRepository) {
        this.progresoRepository = progresoRepository;
        this.materialRepository = materialRepository;
    }

    @GetMapping
    public ProgresoResumenDto resumen(Authentication auth) {
        return construirResumen((Integer) auth.getPrincipal());
    }

    @PostMapping("/{materialId}")
    public ResponseEntity<?> marcarEstudiado(@PathVariable("materialId") Integer materialId,
                                             Authentication auth) {
        Integer yo = (Integer) auth.getPrincipal();
        if (!materialRepository.existsById(materialId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", "El material no existe"));
        }
        if (!progresoRepository.existsById(new ProgresoId(yo, materialId))) {
            progresoRepository.save(new Progreso(yo, materialId));
        }
        return ResponseEntity.ok(construirResumen(yo));
    }

    private ProgresoResumenDto construirResumen(Integer usuarioId) {
        long total = materialRepository.count();
        List<Integer> ids = progresoRepository.findByUsuarioId(usuarioId).stream()
                .map(Progreso::getMaterialId)
                .toList();
        int porcentaje = total == 0 ? 0 : (int) Math.round(ids.size() * 100.0 / total);
        return new ProgresoResumenDto(total, ids.size(), porcentaje, ids);
    }
}