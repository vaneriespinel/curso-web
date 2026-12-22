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
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "cancha")
public class Cancha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // SERIAL: la base asigna el id
    private Integer id;

    @Column(nullable = false, unique = true)
    private String nombre;

    @Column(nullable = false)
    private String deporte;

    @Column(name = "precio_hora", nullable = false)
    private Integer precioHora;

    @Column(nullable = false)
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

    public String getDeporte() {
        return deporte;
    }

    public Integer getPrecioHora() {
        return precioHora;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setDeporte(String deporte) {
        this.deporte = deporte;
    }

    public void setPrecioHora(Integer precioHora) {
        this.precioHora = precioHora;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
