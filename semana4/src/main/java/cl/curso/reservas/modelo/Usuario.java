package cl.curso.reservas.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Tabla usuario de la semana 2, más las columnas que agrega semana4_seguridad.sql:
 *   password_hash VARCHAR(100), rol VARCHAR(20) ('USER' o 'ADMIN')
 */
@Entity
@Table(name = "usuario")
public class Usuario {

    public static final String USER = "USER";
    public static final String ADMIN = "ADMIN";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false, unique = true)
    private String email;

    private String telefono;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    // Nunca la contraseña: su hash BCrypt. Y nunca se devuelve en el JSON (ver UsuarioResponse).
    @Column(name = "password_hash")
    private String passwordHash;

    @Column(nullable = false)
    private String rol = USER;

    protected Usuario() {
    }

    public Usuario(String nombre, String email, String telefono, String passwordHash) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.passwordHash = passwordHash;
    }

    public Integer getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefono() {
        return telefono;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRol() {
        return rol;
    }
}
