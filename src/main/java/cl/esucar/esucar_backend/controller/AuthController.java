package cl.esucar.esucar_backend.controller;

import cl.esucar.esucar_backend.dto.AuthResponse;
import cl.esucar.esucar_backend.dto.LoginRequest;
import cl.esucar.esucar_backend.dto.RegistroRequest;
import cl.esucar.esucar_backend.model.Usuario;
import cl.esucar.esucar_backend.repository.UsuarioRepository;
import cl.esucar.esucar_backend.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registrar(@Valid @RequestBody RegistroRequest req) {
        if (usuarioRepository.existsByNombreUsuario(req.getNombreUsuario())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", "Ese nombre de usuario ya existe"));
        }
        Usuario u = new Usuario();
        u.setNombreUsuario(req.getNombreUsuario());
        u.setNombreCompleto(req.getNombreCompleto());
        u.setContrasenaHash(passwordEncoder.encode(req.getContrasena()));
        u.setRol(req.getRol());
        u = usuarioRepository.save(u);
        return ResponseEntity.status(HttpStatus.CREATED).body(construirRespuesta(u));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        return usuarioRepository.findByNombreUsuario(req.getNombreUsuario())
                .filter(u -> passwordEncoder.matches(req.getContrasena(), u.getContrasenaHash()))
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(construirRespuesta(u)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("mensaje", "Usuario o contraseña incorrectos")));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> manejarValidacion(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(e -> e.getDefaultMessage())
                .orElse("Datos inválidos");
        return ResponseEntity.badRequest().body(Map.of("mensaje", mensaje));
    }

    private AuthResponse construirRespuesta(Usuario u) {
        String token = jwtService.generarToken(u.getId(), u.getNombreUsuario(), u.getRol());
        return new AuthResponse(token, u.getId(), u.getNombreUsuario(), u.getNombreCompleto(), u.getRol());
    }
}