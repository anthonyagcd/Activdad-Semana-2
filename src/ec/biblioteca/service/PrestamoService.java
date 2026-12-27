package ec.biblioteca.service;

import ec.biblioteca.repository.Prestamo;
import ec.biblioteca.repository.PrestamoRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Reglas de negocio de los préstamos. */
public class PrestamoService {
    public static final int MAXIMO_ACTIVOS = 3;
    public static final int DIAS_PRESTAMO = 7;
    private static final BigDecimal MULTA_POR_DIA = new BigDecimal("0.50");

    private final PrestamoRepository repository;

    public PrestamoService(PrestamoRepository repository) {
        this.repository = repository;
    }

    public Prestamo registrar(String cedula, String codigoLibro, String titulo, LocalDate fecha) {
        validarCedula(cedula);
        validarTexto(codigoLibro, "El código del libro es obligatorio");
        validarTexto(titulo, "El título del libro es obligatorio");

        long activos = repository.buscarPorCedula(cedula).stream()
                .filter(Prestamo::estaActivo)
                .count();
        if (activos >= MAXIMO_ACTIVOS) {
            throw new IllegalStateException(
                    "El estudiante ya tiene " + MAXIMO_ACTIVOS + " préstamos activos");
        }
        boolean prestado = repository.listar().stream()
                .anyMatch(p -> p.estaActivo() && p.codigoLibro().equalsIgnoreCase(codigoLibro));
        if (prestado) {
            throw new IllegalStateException("Ese libro ya está prestado");
        }

        Prestamo prestamo = new Prestamo(repository.siguienteId(), cedula, codigoLibro, titulo,
                fecha, fecha.plusDays(DIAS_PRESTAMO), null);
        repository.guardar(prestamo);
        return prestamo;
    }

    /** Registra la devolución y retorna la multa a pagar. */
    public BigDecimal devolver(int id, LocalDate fechaDevolucion) {
        Prestamo prestamo = repository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe el préstamo " + id));
        if (!prestamo.estaActivo()) {
            throw new IllegalStateException("Ese préstamo ya fue devuelto");
        }
        if (fechaDevolucion.isBefore(prestamo.fechaPrestamo())) {
            throw new IllegalArgumentException("La devolución no puede ser anterior al préstamo");
        }
        repository.guardar(prestamo.devolver(fechaDevolucion));
        return calcularMulta(prestamo, fechaDevolucion);
    }

    /** 0,50 USD por cada día posterior a la fecha límite. */
    public BigDecimal calcularMulta(Prestamo prestamo, LocalDate fecha) {
        long atraso = Math.max(0, ChronoUnit.DAYS.between(prestamo.fechaLimite(), fecha));
        return MULTA_POR_DIA.multiply(BigDecimal.valueOf(atraso));
    }

    public List<Prestamo> consultarHistorial(String cedula) {
        validarCedula(cedula);
        return repository.buscarPorCedula(cedula);
    }

    private void validarCedula(String cedula) {
        if (cedula == null || !cedula.matches("\\d{10}")) {
            throw new IllegalArgumentException("La cédula debe tener 10 dígitos");
        }
    }

    private void validarTexto(String texto, String mensaje) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
    }
}
