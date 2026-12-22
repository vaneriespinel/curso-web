package cl.curso.reservas.modelo;

// TODO 1a: escribe aquí la clase Cancha, una @Entity para la tabla "cancha".
//
//   Columna       Tipo en la tabla       Atributo Java
//   id            SERIAL                 Integer id           (@Id + @GeneratedValue IDENTITY)
//   nombre        VARCHAR(50)            String nombre
//   deporte       VARCHAR(20)            String deporte
//   precio_hora   INTEGER                Integer precioHora   (@Column(name = "precio_hora"))
//   activa        BOOLEAN                boolean activa = true
//
// Modelo a seguir: Usuario.java (mismo paquete).
// Necesitas: constructor protected sin parámetros, un constructor con nombre, deporte
// y precioHora, getters, y setters para lo que se puede modificar con PUT.
// OJO: el getter de un boolean se llama isActiva(); así el JSON muestra "activa".
