package cl.esucar.esucar_backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "unidades")
public class Unidad {

    @Id
    @Column(length = 20)
    private String id;

    @Column(name = "codigo_asignatura", nullable = false, length = 20)
    private String codigoAsignatura;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(length = 255)
    private String descripcion;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCodigoAsignatura() { return codigoAsignatura; }
    public void setCodigoAsignatura(String codigoAsignatura) { this.codigoAsignatura = codigoAsignatura; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}