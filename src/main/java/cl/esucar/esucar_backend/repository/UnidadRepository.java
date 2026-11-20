package cl.esucar.esucar_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.esucar.esucar_backend.model.Unidad;

public interface UnidadRepository extends JpaRepository<Unidad, String> {
    List<Unidad> findByCodigoAsignatura(String codigoAsignatura);
}