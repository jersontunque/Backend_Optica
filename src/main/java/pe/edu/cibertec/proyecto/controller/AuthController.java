package pe.edu.cibertec.proyecto.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import pe.edu.cibertec.proyecto.model.Usuario;
import pe.edu.cibertec.proyecto.security.JwtUtil;
import pe.edu.cibertec.proyecto.service.ServicioUsuarios;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final ServicioUsuarios servicioUsuarios;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager,
                          ServicioUsuarios servicioUsuarios,
                          UserDetailsService userDetailsService,
                          JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.servicioUsuarios = servicioUsuarios;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        UserDetails userDetails =
                userDetailsService.loadUserByUsername(request.getEmail());

        String token = jwtUtil.generateToken(userDetails);

        Usuario usuario =
                servicioUsuarios.obtenerPorEmail(request.getEmail());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("idUsuario", usuario.getIdUsuario());
        response.put("rol", usuario.getRol().getNombreRol());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registro(@RequestBody RegistroRequest request) {

        Usuario usuario = servicioUsuarios.crearUsuario(
                request.getTipoDocumento(),
                request.getDocumentoIdentidad(),
                request.getNombres(),
                request.getApellidos(),
                request.getEmail(),
                request.getPassword(),
                request.getTelefono(),
                LocalDate.parse(request.getFechaNacimiento())
        );

        return ResponseEntity.ok(Map.of(
                "mensaje", "Usuario registrado correctamente",
                "idUsuario", usuario.getIdUsuario(),
                "email", usuario.getEmail()
        ));
    }

    public static class LoginRequest {
        private String email;
        private String password;
        public String getEmail() { return email; }
        public String getPassword() { return password; }
        public void setEmail(String email) { this.email = email; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class RegistroRequest {
        private String tipoDocumento;
        private String documentoIdentidad;
        private String nombres;
        private String apellidos;
        private String email;
        private String password;
        private String telefono;
        private String fechaNacimiento; // yyyy-MM-dd

        public String getTipoDocumento() { return tipoDocumento; }
        public String getDocumentoIdentidad() { return documentoIdentidad; }
        public String getNombres() { return nombres; }
        public String getApellidos() { return apellidos; }
        public String getEmail() { return email; }
        public String getPassword() { return password; }
        public String getTelefono() { return telefono; }
        public String getFechaNacimiento() { return fechaNacimiento; }

        public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }
        public void setDocumentoIdentidad(String documentoIdentidad) { this.documentoIdentidad = documentoIdentidad; }
        public void setNombres(String nombres) { this.nombres = nombres; }
        public void setApellidos(String apellidos) { this.apellidos = apellidos; }
        public void setEmail(String email) { this.email = email; }
        public void setPassword(String password) { this.password = password; }
        public void setTelefono(String telefono) { this.telefono = telefono; }
        public void setFechaNacimiento(String fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    }
}
