package cl.curso.reservas.controlador;

// TODO 2d: clase ReservaController (@RestController, @RequestMapping("/reservas")) con:
//   GET  /reservas                        -> 200 con la lista
//   GET  /reservas?canchaId=3&fecha=...   -> 200 con la lista filtrada (filtros opcionales)
//   GET  /reservas/{id}                   -> 200, o 404
//   POST /reservas                        -> 201 con la reserva creada y Location (400 si cancha o usuario no existen)
//   POST /reservas/{id}/cancelar          -> 200 con la reserva cancelada, o 404
// Para recibir la fecha como parámetro:
//   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha
