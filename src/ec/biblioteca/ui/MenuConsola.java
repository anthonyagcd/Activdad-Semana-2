package ec.biblioteca.ui;

import ec.biblioteca.repository.Prestamo;
import ec.biblioteca.service.PrestamoService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** Entrada y salida por consola; las reglas están en el servicio. */
public class MenuConsola {
    private final PrestamoService service;
    private final Scanner entrada;

    public MenuConsola(PrestamoService service, Scanner entrada) {
        this.service = service;
        this.entrada = entrada;
    }

    public void iniciar() {
        String opcion;
        do {
            System.out.println();
            System.out.println("=== BIBLIOTECA UNIVERSITARIA ===");
            System.out.println("1. Registrar préstamo");
            System.out.println("2. Devolver libro y calcular multa");
            System.out.println("3. Consultar historial por cédula");
            System.out.println("0. Salir");
            opcion = leer("Opción");
            try {
                switch (opcion) {
                    case "1" -> registrar();
                    case "2" -> devolver();
                    case "3" -> historial();
                    case "0" -> System.out.println("Hasta pronto");
                    default -> System.out.println("Opción no válida");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: debe ingresar un número");
            } catch (DateTimeParseException e) {
                System.out.println("Error: use el formato AAAA-MM-DD");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (!opcion.equals("0"));
    }

    private void registrar() {
        Prestamo p = service.registrar(leer("Cédula"), leer("Código del libro"),
                leer("Título"), leerFecha("Fecha del préstamo"));
        System.out.println("Préstamo #" + p.id() + " registrado. Devolver hasta " + p.fechaLimite());
    }

    private void devolver() {
        int id = Integer.parseInt(leer("Número de préstamo"));
        BigDecimal multa = service.devolver(id, leerFecha("Fecha de devolución"));
        System.out.println("Devolución registrada. Multa: " + multa.setScale(2) + " USD");
    }

    private void historial() {
        List<Prestamo> prestamos = service.consultarHistorial(leer("Cédula"));
        if (prestamos.isEmpty()) {
            System.out.println("No hay préstamos para esa cédula");
        }
        for (Prestamo p : prestamos) {
            LocalDate corte = p.estaActivo() ? LocalDate.now() : p.fechaDevolucion();
            System.out.printf("#%d %s - %s | prestado %s | límite %s | %s | multa %.2f USD%n",
                    p.id(), p.codigoLibro(), p.titulo(), p.fechaPrestamo(), p.fechaLimite(),
                    p.estaActivo() ? "ACTIVO" : "devuelto " + p.fechaDevolucion(),
                    service.calcularMulta(p, corte));
        }
    }

    private LocalDate leerFecha(String etiqueta) {
        String texto = leer(etiqueta + " (AAAA-MM-DD, Enter = hoy)");
        return texto.isEmpty() ? LocalDate.now() : LocalDate.parse(texto);
    }

    /** Si la entrada se cierra, devuelve "0" para salir del menú. */
    private String leer(String etiqueta) {
        System.out.print(etiqueta + ": ");
        return entrada.hasNextLine() ? entrada.nextLine().trim() : "0";
    }
}
