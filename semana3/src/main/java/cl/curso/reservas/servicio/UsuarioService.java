package cl.curso.reservas.servicio;

import cl.curso.reservas.dto.UsuarioRequest;
import cl.curso.reservas.modelo.Usuario;
import cl.curso.reservas.repositorio.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;

    public UsuarioService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarios.findAll(Sort.by("id"));
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscar(Integer id) {
        return usuarios.findById(id);
    }

    @Transactional
    public Usuario crear(UsuarioRequest req) {
        if (req.nombre() == null || req.email() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "nombre y email son obligatorios");
        }
        if (usuarios.existsByEmail(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese email");
        }
        return usuarios.save(new Usuario(req.nombre(), req.email(), req.telefono()));
    }
}
