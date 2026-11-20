package cl.esucar.esucar_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.esucar.esucar_backend.model.Material;

public interface MaterialRepository extends JpaRepository<Material, Integer> {
    List<Material> findByIdUnidad(String idUnidad);
}