package cl.esucar.esucar_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.esucar.esucar_backend.model.Mensaje;

public interface MensajeRepository extends JpaRepository<Mensaje, Integer> {
    List<Mensaje> findByEmisorIdOrderByIdDesc(Integer emisorId);
    List<Mensaje> findByReceptorIdOrderByIdDesc(Integer receptorId);
}