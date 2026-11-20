package cl.esucar.esucar_backend.controller;

import cl.esucar.esucar_backend.dto.MaterialDto;
import cl.esucar.esucar_backend.model.Material;
import cl.esucar.esucar_backend.repository.MaterialRepository;
import cl.esucar.esucar_backend.repository.UnidadRepository;
import cl.esucar.esucar_backend.service.AlmacenArchivos;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/materiales")
public class MaterialController {

    private static final Set<String> TIPOS = Set.of("GUIA", "LECTURA", "PRESENTACION", "VIDEO");

    private final MaterialRepository materialRepository;
    private final UnidadRepository unidadRepository;
    private final AlmacenArchivos almacen;

    public MaterialController(MaterialRepository materialRepository,
                              UnidadRepository unidadRepository,
                              AlmacenArchivos almacen) {
        this.materialRepository = materialRepository;
        this.unidadRepository = unidadRepository;
        this.almacen = almacen;
    }

    @GetMapping
    public List<MaterialDto> listar(@RequestParam(value = "unidad", required = false) String unidad) {
        List<Material> lista = (unidad == null || unidad.isBlank())
                ? materialRepository.findAll()
                : materialRepository.findByIdUnidad(unidad);
        return lista.stream().map(MaterialController::aDto).toList();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> crear(@RequestParam("titulo") String titulo,
                                   @RequestParam("tipo") String tipo,
                                   @RequestParam("idUnidad") String idUnidad,
                                   @RequestParam(value = "resumen", required = false) String resumen,
                                   @RequestParam(value = "archivo", required = false) MultipartFile archivo,
                                   Authentication auth) {

        if (titulo == null || titulo.isBlank() || titulo.length() > 150) {
            return error("El título es obligatorio y debe tener máximo 150 caracteres");
        }
        String tipoNormalizado = tipo == null ? "" : tipo.trim().toUpperCase();
        if (!TIPOS.contains(tipoNormalizado)) {
            return error("El tipo debe ser GUIA, LECTURA, PRESENTACION o VIDEO");
        }
        if (!unidadRepository.existsById(idUnidad)) {
            return error("La unidad indicada no existe");
        }
        if (resumen != null && resumen.length() > 255) {
            return error("El resumen debe tener máximo 255 caracteres");
        }

        boolean hayArchivo = archivo != null && !archivo.isEmpty();
        if (!hayArchivo && !tipoNormalizado.equals("VIDEO")) {
            return error("Debes adjuntar un archivo PDF");
        }

        String nombreGuardado = null;
        if (hayArchivo) {
            try {
                nombreGuardado = almacen.guardarPdf(archivo);
            } catch (IllegalArgumentException e) {
                return error(e.getMessage());
            } catch (IOException e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("mensaje", "No se pudo guardar el archivo"));
            }
        }

        Material m = new Material();
        m.setTitulo(titulo.trim());
        m.setTipo(tipoNormalizado);
        m.setIdUnidad(idUnidad);
        m.setResumen(resumen == null || resumen.isBlank() ? null : resumen.trim());
        m.setArchivoNombre(nombreGuardado);
        m.setCreadoPor((Integer) auth.getPrincipal());
        m = materialRepository.save(m);

        return ResponseEntity.status(HttpStatus.CREATED).body(aDto(m));
    }

    @GetMapping("/{id}/archivo")
    public ResponseEntity<Resource> descargar(@PathVariable("id") Integer id) {
        Optional<Material> material = materialRepository.findById(id);
        if (material.isEmpty() || material.get().getArchivoNombre() == null) {
            return ResponseEntity.notFound().build();
        }
        Resource recurso = almacen.cargar(material.get().getArchivoNombre());
        if (recurso == null) {
            return ResponseEntity.notFound().build();
        }
        String nombreDescarga = material.get().getTitulo().replaceAll("[^A-Za-z0-9._-]", "_") + ".pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombreDescarga + "\"")
                .body(recurso);
    }

    private static ResponseEntity<?> error(String mensaje) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", mensaje));
    }

    private static MaterialDto aDto(Material m) {
        return new MaterialDto(m.getId(), m.getTitulo(), m.getTipo(), m.getIdUnidad(),
                m.getResumen(), m.getArchivoNombre() != null, m.getFechaPublicacion());
    }
}