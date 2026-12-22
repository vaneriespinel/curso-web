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

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Entity
@Table(name = "reserva")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cancha_id", nullable = false)
    private Cancha cancha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @Column(nullable = false, length = 20)
    private String estado = "CONFIRMADA";

    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn = LocalDateTime.now();

    // CONSTRUCTOR VACÍO
    public Reserva() {
    }

    // CONSTRUCTOR PARA CREAR UNA RESERVA
    public Reserva(Cancha cancha, Usuario usuario,
                   LocalDate fecha, LocalTime horaInicio,
                   LocalTime horaFin) {

        this.cancha = cancha;
        this.usuario = usuario;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    // GETTERS
    public Integer getId() {
        return id;
    }

    public Cancha getCancha() {
        return cancha;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public String getEstado() {
        return estado;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }

    // CANCELAR RESERVA
    public void cancelar() {
        this.estado = "CANCELADA";
    }
}