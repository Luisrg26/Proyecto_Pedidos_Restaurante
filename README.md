# Gestor de Pedidos de Restaurante (RA2 y RA3)

Aplicación de escritorio en **Java (Swing)** desarrollada para el módulo de **Programación Avanzada (2.º DAM)**, centrada en la resolución de un caso de gestión de pedidos de restaurante combinando **algoritmia clásica (RA2)** y **programación heurística (RA3)**.

La aplicación cuenta con una interfaz oscura tipo TPV dividida en dos vistas:
- **Carta:** selección de mesa, filtrado por categorías y subcategorías, búsqueda de platos, ajuste de unidades, envío de comandas a cocina y limpieza/restauración de datos.
- **Cocina y Simulación:** gestión de pedidos en cola (incluida la cancelación de pedidos), ordenación por tiempo de preparación, búsqueda por duración, detección de plato mayoritario y comparación del reparto de carga entre cocineros con y sin heurística, mostrando la traza paso a paso.

---

## Requisitos previos

Para compilar y ejecutar el proyecto sin dependencias externas se necesita:
- **JDK 17** o superior (compatible con Java 17 / 21).
- **IntelliJ IDEA** (recomendado) o cualquier terminal con `javac` y `java` disponibles en el `PATH`.
- Sistema operativo compatible con Java Swing (Windows, Linux o macOS).

No requiere servidor, base de datos ni conexión a internet.

---

## Estructura del proyecto

```text
src/
 └── restaurante/
      ├── Main.java                 # Punto de entrada de la aplicación
      ├── Pedido.java               # Modelo de pedido enviado a cocina
      ├── PlatoCatalogo.java        # Modelo de plato de la carta del TPV
      ├── ResultadoEjecucion.java   # Encapsula resultados, métricas y traza de pasos
      ├── AlgoritmosClasicos.java   # Ordenación (Merge Sort), búsqueda binaria y mayoría (RA2)
      ├── HeuristicaCocineros.java  # Asignación base y heurística LPT + menor carga (RA3)
      ├── DatosEjemplo.java         # Catálogo inicial y pedidos de ejemplo para pruebas
      ├── TarjetaPlatoPanel.java    # Tarjeta visual de plato dibujada con Graphics2D
      └── VentanaRestaurante.java   # Interfaz gráfica principal (TPV + Cocina y Simulación)
