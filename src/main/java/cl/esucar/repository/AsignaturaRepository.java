package cl.esucar.esucar_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.esucar.esucar_backend.model.Asignatura;

public interface AsignaturaRepository extends JpaRepository<Asignatura, String> {
}