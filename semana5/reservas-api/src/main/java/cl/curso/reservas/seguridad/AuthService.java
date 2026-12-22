package cl.curso.reservas.seguridad;

import cl.curso.reservas.dto.LoginRequest;
import cl.curso.reservas.dto.LoginResponse;
import cl.curso.reservas.dto.RegistroRequest;
import cl.curso.reservas.dto.UsuarioResponse;
import cl.curso.reservas.error.ConflictoException;
import cl.curso.reservas.error.CredencialesInvalidasException;
import cl.curso.reservas.modelo.Usuario;
import cl.curso.reservas.repositorio.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokens;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder, TokenService tokens) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.tokens = tokens;
    }

    @Transactional
    public UsuarioResponse registrar(RegistroRequest req) {
        if (usuarios.existsByEmail(req.email())) {
            throw new ConflictoException("Ya existe un usuario con el email " + req.email());
        }
        // Se guarda el HASH, nunca la contraseña. Los usuarios nuevos siempre son USER.
        String hash = passwordEncoder.encode(req.password());
        Usuario nuevo = usuarios.save(new Usuario(req.nombre(), req.email(), req.telefono(), hash));
        return UsuarioResponse.desde(nuevo);
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        // Mismo mensaje si el email no existe o si la contraseña está mal:
        // así nadie puede averiguar qué emails están registrados.
        Usuario usuario = usuarios.findByEmail(req.email())
                .orElseThrow(() -> new CredencialesInvalidasException("Email o contraseña incorrectos"));
        // matches() calcula el hash de lo que llegó y lo compara con el guardado
        if (usuario.getPasswordHash() == null || !passwordEncoder.matches(req.password(), usuario.getPasswordHash())) {
            throw new CredencialesInvalidasException("Email o contraseña incorrectos");
        }
        return new LoginResponse(tokens.generar(usuario), "Bearer", tokens.segundosValidez());
    }
}
