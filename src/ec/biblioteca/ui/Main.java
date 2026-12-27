package ec.biblioteca.ui;

import ec.biblioteca.repository.PrestamoRepositoryEnMemoria;
import ec.biblioteca.service.PrestamoService;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        PrestamoService service = new PrestamoService(new PrestamoRepositoryEnMemoria());
        new MenuConsola(service, new Scanner(System.in)).iniciar();
    }
}
