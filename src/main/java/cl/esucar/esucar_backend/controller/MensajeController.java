package cl.esucar.esucar_backend.controller;

import cl.esucar.esucar_backend.dto.MensajeDto;
import cl.esucar.esucar_backend.dto.NuevoMensajeRequest;
import cl.esucar.esucar_backend.dto.RespuestaRequest;
import cl.esucar.esucar_backend.model.Asignatura;
import cl.esucar.esucar_backend.model.Material;
import cl.esucar.esucar_backend.model.Mensaje;
import cl.esucar.esucar_backend.model.Unidad;
import cl.esucar.esucar_backend.model.Usuario;
import cl.esucar.esucar_backend.repository.AsignaturaRepository;
import cl.esucar.esucar_backend.repository.MaterialRepository;
import cl.esucar.esucar_backend.repository.MensajeRepository;
import cl.esucar.esucar_backend.repository.UnidadRepository;
import cl.esucar.esucar_backend.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/mensajes")
public class MensajeController {

    private final MensajeRepository mensajeRepository;
    private final UnidadRepository unidadRepository;
    private final AsignaturaRepository asignaturaRepository;
    private final MaterialRepository materialRepository;
    private final UsuarioRepository usuarioRepository;

    public MensajeController(MensajeRepository mensajeRepository,
                             UnidadRepository unidadRepository,
                             AsignaturaRepository asignaturaRepository,
                             MaterialRepository materialRepository,
                             UsuarioRepository usuarioRepository) {
        this.mensajeRepository = mensajeRepository;
        this.unidadRepository = unidadRepository;
        this.asignaturaRepository = asignaturaRepository;
        this.materialRepository = materialRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public List<MensajeDto> listar(Authentication auth) {
        Integer yo = (Integer) auth.getPrincipal();
        boolean esDocente = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_DOCENTE"));
        List<Mensaje> lista = esDocente
                ? mensajeRepository.findByReceptorIdOrderByIdDesc(yo)
                : mensajeRepository.findByEmisorIdOrderByIdDesc(yo);
        return lista.stream().map(this::aDto).toList();
    }

    @PostMapping
    public ResponseEntity<?> enviar(@Valid @RequestBody NuevoMensajeRequest req, Authentication auth) {
        Integer yo = (Integer) auth.getPrincipal();

        Optional<Unidad> unidad = unidadRepository.findById(req.idUnidad());
        if (unidad.isEmpty()) {
            return error(HttpStatus.BAD_REQUEST, "La unidad indicada no existe");
        }

        if (req.idMaterial() != null) {
            Optional<Material> material = materialRepository.findById(req.idMaterial());
            if (material.isEmpty() || !material.get().getIdUnidad().equals(req.idUnidad())) {
                return error(HttpStatus.BAD_REQUEST, "El material no existe o no pertenece a esa unidad");
            }
        }

        Optional<Asignatura> asignatura = asignaturaRepository.findById(unidad.get().getCodigoAsignatura());
        if (asignatura.isEmpty() || asignatura.get().getDocenteId() == null) {
            return error(HttpStatus.CONFLICT, "Esta asignatura no tiene un docente asignado");
        }

        Mensaje m = new Mensaje();
        m.setEmisorId(yo);
        m.setReceptorId(asignatura.get().getDocenteId());
        m.setIdUnidad(req.idUnidad());
        m.setIdMaterial(req.idMaterial());
        m.setAsunto(req.asunto().trim());
        m.setContenido(req.contenido().trim());
        m.setRespondido(false);
        m = mensajeRepository.save(m);

        Mensaje guardado = mensajeRepository.findById(m.getId()).orElse(m);
        return ResponseEntity.status(HttpStatus.CREATED).body(aDto(guardado));
    }

    @PostMapping("/{id}/respuesta")
    public ResponseEntity<?> responder(@PathVariable("id") Integer id,
                                       @Valid @RequestBody RespuestaRequest req,
                                       Authentication auth) {
        Integer yo = (Integer) auth.getPrincipal();
        Optional<Mensaje> encontrado = mensajeRepository.findById(id);
        if (encontrado.isEmpty()) {
            return error(HttpStatus.NOT_FOUND, "El mensaje no existe");
        }
        Mensaje m = encontrado.get();
        if (!m.getReceptorId().equals(yo)) {
            return error(HttpStatus.FORBIDDEN, "Solo el docente destinatario puede responder este mensaje");
        }
        if (Boolean.TRUE.equals(m.getRespondido())) {
            return error(HttpStatus.CONFLICT, "Este mensaje ya fue respondido");
        }
        m.setRespuesta(req.respuesta().trim());
        m.setRespondido(true);
        m.setFechaRespuesta(LocalDateTime.now());
        mensajeRepository.save(m);
        return ResponseEntity.ok(aDto(mensajeRepository.findById(id).orElse(m)));
    }

    private ResponseEntity<?> error(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(Map.of("mensaje", mensaje));
    }

    private String nombre(Integer usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .map(Usuario::getNombreCompleto)
                .orElse("Usuario desconocido");
    }

    private MensajeDto aDto(Mensaje m) {
        return new MensajeDto(m.getId(), nombre(m.getEmisorId()), nombre(m.getReceptorId()),
                m.getIdUnidad(), m.getIdMaterial(), m.getAsunto(), m.getContenido(),
                m.getFechaHora(), Boolean.TRUE.equals(m.getRespondido()),
                m.getRespuesta(), m.getFechaRespuesta());
    }
}