package ec.biblioteca.repository;

import java.util.List;
import java.util.Optional;

/** Contrato entre la capa de servicio y la capa de datos. */
public interface PrestamoRepository {
    int siguienteId();

    /** Inserta el préstamo o reemplaza el que tenga el mismo id. */
    void guardar(Prestamo prestamo);

    Optional<Prestamo> buscarPorId(int id);

    List<Prestamo> buscarPorCedula(String cedula);

    List<Prestamo> listar();
}
