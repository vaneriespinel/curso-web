package cl.curso.reservas.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Tabla reserva de la semana 2:
 *   id SERIAL, cancha_id -> cancha, usuario_id -> usuario, fecha DATE,
 *   hora_inicio TIME, hora_fin TIME, estado VARCHAR(20), creada_en TIMESTAMP
 */
@Entity
@Table(name = "reserva")
public class Reserva {

    public static final String CONFIRMADA = "CONFIRMADA";
    public static final String CANCELADA = "CANCELADA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Clave foránea cancha_id: en Java, el objeto Cancha completo
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cancha_id")
    private Cancha cancha;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDate fecha;              // DATE      <-> LocalDate

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;         // TIME      <-> LocalTime

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @Column(nullable = false)
    private String estado = CONFIRMADA;

    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn = LocalDateTime.now();   // TIMESTAMP <-> LocalDateTime

    protected Reserva() {
    }

    public Reserva(Cancha cancha, Usuario usuario, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) {
        this.cancha = cancha;
        this.usuario = usuario;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public void cancelar() {
        this.estado = CANCELADA;
    }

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
}
