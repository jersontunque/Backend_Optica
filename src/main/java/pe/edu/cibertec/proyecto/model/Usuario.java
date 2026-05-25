package pe.edu.cibertec.proyecto.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "usuarios")
public class Usuario implements UserDetails {

    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_usuario;

    @Setter
    @Getter
    @Column(nullable = false)
    private String nombres;

    @Setter
    @Getter
    @Column(nullable = false)
    private String apellidos;

    @Setter
    @Getter
    @Column(nullable = false, unique = true)
    private String email;

    @Setter
    @Column(nullable = false)
    private String password;

    @Getter
    @Setter
    @ManyToOne
    @JoinColumn(name = "id_rol")
    private Rol rol;

    @Setter
    @Getter
    @Column(name = "tipo_documento")
    private String tipoDocumento;

    @Setter
    @Getter
    @Column(name = "documento_identidad", unique = true)
    private String documentoIdentidad;

    @Setter
    @Getter
    @Column
    private String telefono;

    @Getter
    @Setter
    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    public Usuario() {}

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String rolNombre = rol.getNombre_rol(); // tu campo del rol
        if (!rolNombre.startsWith("ROLE_")) {
            rolNombre = "ROLE_" + rolNombre;
        }
        return List.of(new SimpleGrantedAuthority(rolNombre));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    public Long getIdUsuario() {
        return id_usuario;
    }

}
