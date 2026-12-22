package cl.curso.reservas.servicio;

// TODO 2c: clase ReservaService (@Service) que recibe en su constructor
// ReservaRepository, CanchaRepository y UsuarioRepository, con:
//   List<ReservaResponse> listar(Integer canchaId, LocalDate fecha)
//       los dos filtros son opcionales (pueden ser null); orden: fecha y hora de inicio
//   Optional<ReservaResponse> buscar(Integer id)
//   ReservaResponse crear(ReservaRequest req)
//       si la cancha o el usuario no existen: 400 Bad Request
//       (throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No existe la cancha ..."))
//   Optional<ReservaResponse> cancelar(Integer id)
// Marca los métodos con @Transactional (los de lectura con readOnly = true):
// es necesario para poder leer reserva.getCancha().getNombre() al armar la respuesta.
