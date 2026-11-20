package cl.esucar.esucar_backend.model;

import java.io.Serializable;
import java.util.Objects;

public class ProgresoId implements Serializable {

    private Integer usuarioId;
    private Integer materialId;

    public ProgresoId() {}

    public ProgresoId(Integer usuarioId, Integer materialId) {
        this.usuarioId = usuarioId;
        this.materialId = materialId;
    }

    public Integer getUsuarioId() { return usuarioId; }
    public Integer getMaterialId() { return materialId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProgresoId)) return false;
        ProgresoId that = (ProgresoId) o;
        return Objects.equals(usuarioId, that.usuarioId) && Objects.equals(materialId, that.materialId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuarioId, materialId);
    }
}