# Préstamos de biblioteca (Java 17)

Capas: `ui`, `service` y `repository` (persistencia en `data/prestamos.csv` mediante `PrestamoRepositoryArchivo`).

```
javac --release 17 -encoding UTF-8 -d out -sourcepath src src/ec/biblioteca/ui/Main.java
java -cp out ec.biblioteca.ui.Main
```

Reglas: máximo 3 préstamos activos por estudiante, plazo de 7 días y multa de 0,50 USD por día de atraso.
