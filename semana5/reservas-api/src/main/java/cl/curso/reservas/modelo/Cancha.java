package cl.curso.reservas.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Tabla cancha de la semana 2:
 *   id SERIAL, nombre VARCHAR(50) UNIQUE, deporte VARCHAR(20),
 *   precio_hora INTEGER, activa BOOLEAN DEFAULT true
 */
@Entity
@Table(name = "cancha")
public class Cancha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String nombre;

    @Column(nullable = false)
    private String deporte;      // FUTBOL, TENIS, PADEL o BASQUETBOL (lo valida el CHECK de la tabla)

    @Column(name = "precio_hora", nullable = false)
    private Integer precioHora;

    private boolean activa = true;

    protected Cancha() {
    }

    public Cancha(String nombre, String deporte, Integer precioHora) {
        this.nombre = nombre;
        this.deporte = deporte;
        this.precioHora = precioHora;
    }

    public Integer getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDeporte() {
        return deporte;
    }

    public void setDeporte(String deporte) {
        this.deporte = deporte;
    }

    public Integer getPrecioHora() {
        return precioHora;
    }

    public void setPrecioHora(Integer precioHora) {
        this.precioHora = precioHora;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
