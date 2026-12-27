package ec.biblioteca.repository;

import java.time.LocalDate;

/** Préstamo de un libro físico. fechaDevolucion es null mientras siga activo. */
public record Prestamo(int id, String cedula, String codigoLibro, String titulo,
                       LocalDate fechaPrestamo, LocalDate fechaLimite,
                       LocalDate fechaDevolucion) {

    public boolean estaActivo() {
        return fechaDevolucion == null;
    }

    public Prestamo devolver(LocalDate fecha) {
        return new Prestamo(id, cedula, codigoLibro, titulo, fechaPrestamo, fechaLimite, fecha);
    }
}
