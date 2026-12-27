package ec.biblioteca.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Implementación provisional en memoria: los datos se pierden al salir. */
public class PrestamoRepositoryEnMemoria implements PrestamoRepository {
    private final Map<Integer, Prestamo> prestamos = new LinkedHashMap<>();

    @Override
    public int siguienteId() {
        return prestamos.size() + 1;
    }

    @Override
    public void guardar(Prestamo prestamo) {
        prestamos.put(prestamo.id(), prestamo);
    }

    @Override
    public Optional<Prestamo> buscarPorId(int id) {
        return Optional.ofNullable(prestamos.get(id));
    }

    @Override
    public List<Prestamo> buscarPorCedula(String cedula) {
        return prestamos.values().stream()
                .filter(p -> p.cedula().equals(cedula))
                .toList();
    }

    @Override
    public List<Prestamo> listar() {
        return new ArrayList<>(prestamos.values());
    }
}
