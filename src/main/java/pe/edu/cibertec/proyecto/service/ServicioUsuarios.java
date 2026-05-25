package pe.edu.cibertec.proyecto.service;

import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import pe.edu.cibertec.proyecto.model.Rol;
import pe.edu.cibertec.proyecto.model.Usuario;
import pe.edu.cibertec.proyecto.repository.RolRepository;
import pe.edu.cibertec.proyecto.repository.UsuarioRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class ServicioUsuarios implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public ServicioUsuarios(UsuarioRepository usuarioRepository,
                            RolRepository rolRepository,
                            @Lazy PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 🔐 USADO POR SPRING SECURITY + JWT
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        return new User(
                usuario.getEmail(),
                usuario.getPassword(),
                List.of(
                        new SimpleGrantedAuthority(
                                usuario.getRol().getNombreRol().startsWith("ROLE_")
                                        ? usuario.getRol().getNombreRol()
                                        : "ROLE_" + usuario.getRol().getNombreRol()
                        )
                )
        );

    }

    // 🔎 USO INTERNO (controllers, servicios)
    public Usuario obtenerPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    // 🆕 REGISTRO DE USUARIO CLIENTE
    public Usuario crearUsuario(String tipoDocumento,
                                String documentoIdentidad,
                                String nombres,
                                String apellidos,
                                String email,
                                String password,
                                String telefono,
                                LocalDate fechaNacimiento) {

        if (usuarioRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("El email ya está registrado");
        }

        Rol rolCliente = rolRepository.findById(2) // ROLE_CLIENTE
                .orElseThrow(() -> new IllegalStateException("Rol CLIENTE no encontrado"));

        Usuario usuario = new Usuario();
        usuario.setTipoDocumento(tipoDocumento);
        usuario.setDocumentoIdentidad(documentoIdentidad);
        usuario.setNombres(nombres);
        usuario.setApellidos(apellidos);
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setTelefono(telefono);
        usuario.setFechaNacimiento(fechaNacimiento);
        usuario.setRol(rolCliente);

        return usuarioRepository.save(usuario);
    }

    public Usuario guardar(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    public boolean existePorEmail(String email) {
        return usuarioRepository.findByEmail(email).isPresent();
    }
}
