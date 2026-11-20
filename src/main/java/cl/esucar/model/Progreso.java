package cl.esucar.esucar_backend.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@Table(name = "progreso")
@IdClass(ProgresoId.class)
public class Progreso {

    @Id
    @Column(name = "usuario_id")
    private Integer usuarioId;

    @Id
    @Column(name = "material_id")
    private Integer materialId;

    @Column(name = "estudiado_en", insertable = false, updatable = false)
    private LocalDateTime estudiadoEn;

    public Progreso() {}

    public Progreso(Integer usuarioId, Integer materialId) {
        this.usuarioId = usuarioId;
        this.materialId = materialId;
    }

    public Integer getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }
    public Integer getMaterialId() { return materialId; }
    public void setMaterialId(Integer materialId) { this.materialId = materialId; }
    public LocalDateTime getEstudiadoEn() { return estudiadoEn; }
}