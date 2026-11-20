package cl.esucar.esucar_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.esucar.esucar_backend.model.Progreso;
import cl.esucar.esucar_backend.model.ProgresoId;

public interface ProgresoRepository extends JpaRepository<Progreso, ProgresoId> {
    List<Progreso> findByUsuarioId(Integer usuarioId);
}