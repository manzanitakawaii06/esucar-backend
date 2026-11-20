package cl.esucar.esucar_backend.dto;

public class AuthResponse {

    private final String token;
    private final Integer id;
    private final String nombreUsuario;
    private final String nombreCompleto;
    private final String rol;

    public AuthResponse(String token, Integer id, String nombreUsuario, String nombreCompleto, String rol) {
        this.token = token;
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
    }

    public String getToken() { return token; }
    public Integer getId() { return id; }
    public String getNombreUsuario() { return nombreUsuario; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getRol() { return rol; }
}