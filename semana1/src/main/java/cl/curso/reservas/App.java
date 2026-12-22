package cl.curso.reservas;

import cl.curso.reservas.modelo.Reserva;
import cl.curso.reservas.repositorio.ReservaRepositorioMemoria;
import cl.curso.reservas.servicio.ReservaServicio;
import cl.curso.reservas.servicio.ReservaSolapadaException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Menú de consola. Esta capa solo pide datos y muestra resultados;
 * las reglas viven en ReservaServicio.
 * (En la semana 3 esta clase se reemplaza por un controlador REST.)
 */
public class App {

    public static void main(String[] args) {
        ReservaServicio servicio = new ReservaServicio(new ReservaRepositorioMemoria());
        Scanner sc = new Scanner(System.in);

        boolean seguir = true;
        while (seguir) {
            System.out.println();
            System.out.println("=== Reservas de canchas ===");
            System.out.println("1) Crear reserva");
            System.out.println("2) Listar todas");
            System.out.println("3) Listar por cancha");
            System.out.println("4) Cancelar reserva");
            System.out.println("0) Salir");
            System.out.print("Opción: ");
            String opcion = sc.nextLine().trim();

            try {
                switch (opcion) {
                    case "1" -> crear(sc, servicio);
                    case "2" -> mostrar(servicio.listarTodas());
                    case "3" -> {
                        System.out.print("Cancha: ");
                        mostrar(servicio.listarPorCancha(sc.nextLine().trim()));
                    }
                    case "4" -> {
                        System.out.print("Id a cancelar: ");
                        int id = Integer.parseInt(sc.nextLine().trim());
                        System.out.println(servicio.cancelar(id) ? "Cancelada." : "No existe ese id.");
                    }
                    case "0" -> seguir = false;
                    default -> System.out.println("Opción inválida.");
                }
            } catch (ReservaSolapadaException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (DateTimeParseException e) {
                System.out.println("Error: formato de fecha u hora inválido.");
            } catch (UnsupportedOperationException e) {
                System.out.println("Pendiente: " + e.getMessage());
            }
        }
        System.out.println("¡Hasta luego!");
    }

    private static void crear(Scanner sc, ReservaServicio servicio) {
        System.out.print("Cancha: ");
        String cancha = sc.nextLine().trim();
        System.out.print("Cliente: ");
        String cliente = sc.nextLine().trim();
        System.out.print("Fecha (AAAA-MM-DD): ");
        LocalDate fecha = LocalDate.parse(sc.nextLine().trim());
        System.out.print("Hora inicio (HH:MM): ");
        LocalTime inicio = LocalTime.parse(sc.nextLine().trim());
        System.out.print("Hora fin (HH:MM): ");
        LocalTime fin = LocalTime.parse(sc.nextLine().trim());

        Reserva r = servicio.crear(cancha, cliente, fecha, inicio, fin);
        System.out.println("Creada: " + r);
    }

    private static void mostrar(List<Reserva> reservas) {
        if (reservas.isEmpty()) {
            System.out.println("(sin reservas)");
        }
        for (Reserva r : reservas) {
            System.out.println(r);
        }
    }
}
