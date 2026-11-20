package cl.esucar.esucar_backend.controller;

import cl.esucar.esucar_backend.dto.AsignaturaDto;
import cl.esucar.esucar_backend.dto.UnidadDto;
import cl.esucar.esucar_backend.model.Usuario;
import cl.esucar.esucar_backend.repository.AsignaturaRepository;
import cl.esucar.esucar_backend.repository.UnidadRepository;
import cl.esucar.esucar_backend.repository.UsuarioRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/asignaturas")
public class AsignaturaController {

    private final AsignaturaRepository asignaturaRepository;
    private final UnidadRepository unidadRepository;
    private final UsuarioRepository usuarioRepository;

    public AsignaturaController(AsignaturaRepository asignaturaRepository,
                                UnidadRepository unidadRepository,
                                UsuarioRepository usuarioRepository) {
        this.asignaturaRepository = asignaturaRepository;
        this.unidadRepository = unidadRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public List<AsignaturaDto> listar() {
        return asignaturaRepository.findAll().stream().map(a -> {
            String docente = a.getDocenteId() == null
                    ? "Sin docente asignado"
                    : usuarioRepository.findById(a.getDocenteId())
                        .map(Usuario::getNombreCompleto)
                        .orElse("Sin docente asignado");
            List<UnidadDto> unidades = unidadRepository.findByCodigoAsignatura(a.getCodigo()).stream()
                    .map(u -> new UnidadDto(u.getId(), u.getTitulo(), u.getDescripcion()))
                    .toList();
            return new AsignaturaDto(a.getCodigo(), a.getNombre(), docente, unidades);
        }).toList();
    }
}