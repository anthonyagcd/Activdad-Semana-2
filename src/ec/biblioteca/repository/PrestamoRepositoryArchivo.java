package ec.biblioteca.repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementación persistente en archivo CSV (UTF-8) de la capa de repositorio.
 * Conserva los préstamos en disco entre ejecuciones del programa.
 */
public class PrestamoRepositoryArchivo implements PrestamoRepository {
    private static final Path RUTA_POR_DEFECTO = Path.of("data", "prestamos.csv");
    private static final String ENCABEZADO = "id;cedula;codigoLibro;titulo;fechaPrestamo;fechaLimite;fechaDevolucion";

    private final Path rutaArchivo;
    private final Map<Integer, Prestamo> prestamos = new LinkedHashMap<>();

    public PrestamoRepositoryArchivo() {
        this(RUTA_POR_DEFECTO);
    }

    public PrestamoRepositoryArchivo(Path rutaArchivo) {
        this.rutaArchivo = Objects.requireNonNull(rutaArchivo, "La ruta del archivo es obligatoria");
        cargarDesdeArchivo();
    }

    @Override
    public int siguienteId() {
        return prestamos.keySet().stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0) + 1;
    }

    @Override
    public void guardar(Prestamo prestamo) {
        Objects.requireNonNull(prestamo, "El préstamo no puede ser nulo");
        prestamos.put(prestamo.id(), prestamo);
        persistirEnArchivo();
    }

    @Override
    public Optional<Prestamo> buscarPorId(int id) {
        return Optional.ofNullable(prestamos.get(id));
    }

    @Override
    public List<Prestamo> buscarPorCedula(String cedula) {
        if (cedula == null) {
            return List.of();
        }
        return prestamos.values().stream()
                .filter(p -> p.cedula().equals(cedula))
                .toList();
    }

    @Override
    public List<Prestamo> listar() {
        return List.copyOf(prestamos.values());
    }

    private void cargarDesdeArchivo() {
        if (!Files.exists(rutaArchivo)) {
            return;
        }
        try {
            List<String> lineas = Files.readAllLines(rutaArchivo, StandardCharsets.UTF_8);
            for (int i = 0; i < lineas.size(); i++) {
                String linea = lineas.get(i).trim();
                if (linea.isEmpty() || (i == 0 && linea.equals(ENCABEZADO))) {
                    continue;
                }
                Prestamo prestamo = deserializar(linea);
                prestamos.put(prestamo.id(), prestamo);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el archivo de préstamos: " + rutaArchivo, e);
        }
    }

    private void persistirEnArchivo() {
        try {
            Path padre = rutaArchivo.getParent();
            if (padre != null) {
                Files.createDirectories(padre);
            }
            List<String> lineas = new ArrayList<>();
            lineas.add(ENCABEZADO);
            for (Prestamo p : prestamos.values()) {
                lineas.add(serializar(p));
            }
            Files.write(rutaArchivo, lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar el archivo de préstamos: " + rutaArchivo, e);
        }
    }

    private String serializar(Prestamo p) {
        String devolucion = p.fechaDevolucion() == null ? "" : p.fechaDevolucion().toString();
        return String.join(";",
                String.valueOf(p.id()),
                escapar(p.cedula()),
                escapar(p.codigoLibro()),
                escapar(p.titulo()),
                p.fechaPrestamo().toString(),
                p.fechaLimite().toString(),
                devolucion);
    }

    private Prestamo deserializar(String linea) {
        List<String> campos = dividirCampos(linea);
        if (campos.size() != 7) {
            throw new IllegalStateException("Registro de préstamo corrupto en archivo: " + linea);
        }
        int id = Integer.parseInt(campos.get(0));
        String cedula = campos.get(1);
        String codigoLibro = campos.get(2);
        String titulo = campos.get(3);
        LocalDate fechaPrestamo = LocalDate.parse(campos.get(4));
        LocalDate fechaLimite = LocalDate.parse(campos.get(5));
        LocalDate fechaDevolucion = campos.get(6).isEmpty() ? null : LocalDate.parse(campos.get(6));
        return new Prestamo(id, cedula, codigoLibro, titulo, fechaPrestamo, fechaLimite, fechaDevolucion);
    }

    private String escapar(String valor) {
        return valor.replace("\\", "\\\\")
                .replace(";", "\\;")
                .replace("\r", "")
                .replace("\n", " ");
    }

    private List<String> dividirCampos(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean escapado = false;
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (escapado) {
                actual.append(c);
                escapado = false;
            } else if (c == '\\') {
                escapado = true;
            } else if (c == ';') {
                campos.add(actual.toString());
                actual.setLength(0);
            } else {
                actual.append(c);
            }
        }
        campos.add(actual.toString());
        return campos;
    }
}
