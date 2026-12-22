package cl.curso.reservas.modelo;

// TODO 2a: escribe aquí la clase Reserva, una @Entity para la tabla "reserva".
//
//   Columna       Tipo en la tabla       Atributo Java
//   id            SERIAL                 Integer id
//   cancha_id     INTEGER -> cancha      Cancha cancha       (@ManyToOne + @JoinColumn(name = "cancha_id"))
//   usuario_id    INTEGER -> usuario     Usuario usuario     (@ManyToOne + @JoinColumn(name = "usuario_id"))
//   fecha         DATE                   LocalDate fecha
//   hora_inicio   TIME                   LocalTime horaInicio
//   hora_fin      TIME                   LocalTime horaFin
//   estado        VARCHAR(20)            String estado = "CONFIRMADA"
//   creada_en     TIMESTAMP              LocalDateTime creadaEn = LocalDateTime.now()
//
// Modelo a seguir: Libro.java del ejemplo biblioteca-api (tiene un @ManyToOne).
// Agrega un método cancelar() que cambie el estado a "CANCELADA".
