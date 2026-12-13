package restaurante;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class HeuristicaCocineros {

    private static class EstadoCocinero implements Comparable<EstadoCocinero> {
        final int id;
        int cargaTotal;
        final List<Pedido> asignados = new ArrayList<>();

        EstadoCocinero(int id) {
            this.id = id;
        }

        @Override
        public int compareTo(EstadoCocinero otro) {
            if (this.cargaTotal != otro.cargaTotal) {
                return Integer.compare(this.cargaTotal, otro.cargaTotal);
            }
            return Integer.compare(this.id, otro.id);
        }
    }

    /**
     * Versión inicial (sin heurística de ordenación): asigna los pedidos en orden de llegada
     * al cocinero con menor carga acumulada hasta el momento.
     */
    public ResultadoEjecucion asignarSinOrdenacion(List<Pedido> pedidos, int numCocineros) {
        long inicio = System.nanoTime();
        int operaciones = 0;
        List<String> pasos = new ArrayList<>();

        int nCocineros = Math.max(1, numCocineros);
        PriorityQueue<EstadoCocinero> cola = new PriorityQueue<>();
        List<EstadoCocinero> todos = new ArrayList<>();

        for (int i = 1; i <= nCocineros; i++) {
            EstadoCocinero c = new EstadoCocinero(i);
            cola.add(c);
            todos.add(c);
        }

        pasos.add("Estrategia BASE (orden de llegada, sin LPT) con " + nCocineros + " cocineros.");

        for (Pedido p : pedidos) {
            operaciones++;
            EstadoCocinero c = cola.poll();
            int cargaPrevia = c.cargaTotal;
            c.cargaTotal += p.getTiempoPreparacionMin();
            c.asignados.add(p);
            cola.add(c);

            pasos.add(String.format("Pedido #%d (%d min) -> Cocinero %d (carga %d -> %d min)",
                    p.getId(), p.getTiempoPreparacionMin(), c.id, cargaPrevia, c.cargaTotal));
        }

        int makespan = calcularMakespan(todos);
        pasos.add("Tiempo total de finalización (makespan) BASE: " + makespan + " min.");
        pasos.addAll(formatearCargas(todos));

        long duracion = System.nanoTime() - inicio;
        String resumen = String.format("BASE -> Makespan: %d min | Operaciones: %d | Tiempo CPU: %.3f ms",
                makespan, operaciones, duracion / 1_000_000.0);

        ResultadoEjecucion res = new ResultadoEjecucion(pedidos, resumen, operaciones, makespan, duracion);
        pasos.forEach(res::agregarPaso);
        return res;
    }

    /**
     * Versión heurística (LPT + Min-Carga): ordena primero los pedidos de mayor duración
     * y asigna cada uno al cocinero actualmente más libre para equilibrar el makespan.
     */
    public ResultadoEjecucion asignarHeuristicaLPT(List<Pedido> pedidos, int numCocineros) {
        long inicio = System.nanoTime();
        int operaciones = 0;
        List<String> pasos = new ArrayList<>();

        int nCocineros = Math.max(1, numCocineros);
        List<Pedido> ordenadosLPT = new ArrayList<>(pedidos);
        ordenadosLPT.sort(Comparator.comparingInt(Pedido::getTiempoPreparacionMin).reversed()
                .thenComparingInt(Pedido::getId));
        operaciones += ordenadosLPT.size() * 2;

        pasos.add("Heurística LPT (mayor duración primero) + asignación a cocinero con menor carga (" + nCocineros + " cocineros).");
        pasos.add("Orden priorizado: " + ordenadosLPT.stream()
                .map(p -> "#" + p.getId() + "(" + p.getTiempoPreparacionMin() + "m)")
                .toList());

        PriorityQueue<EstadoCocinero> cola = new PriorityQueue<>();
        List<EstadoCocinero> todos = new ArrayList<>();
        for (int i = 1; i <= nCocineros; i++) {
            EstadoCocinero c = new EstadoCocinero(i);
            cola.add(c);
            todos.add(c);
        }

        for (Pedido p : ordenadosLPT) {
            operaciones++;
            EstadoCocinero c = cola.poll();
            int cargaPrevia = c.cargaTotal;
            c.cargaTotal += p.getTiempoPreparacionMin();
            c.asignados.add(p);
            cola.add(c);

            pasos.add(String.format("Heurística asigna Pedido #%d (%d min) -> Cocinero %d (carga %d -> %d min)",
                    p.getId(), p.getTiempoPreparacionMin(), c.id, cargaPrevia, c.cargaTotal));
        }

        int makespan = calcularMakespan(todos);
        pasos.add("Tiempo total de finalización (makespan) HEURÍSTICA: " + makespan + " min.");
        pasos.addAll(formatearCargas(todos));

        long duracion = System.nanoTime() - inicio;
        String resumen = String.format("HEURÍSTICA LPT -> Makespan: %d min | Operaciones: %d | Tiempo CPU: %.3f ms",
                makespan, operaciones, duracion / 1_000_000.0);

        ResultadoEjecucion res = new ResultadoEjecucion(ordenadosLPT, resumen, operaciones, makespan, duracion);
        pasos.forEach(res::agregarPaso);
        return res;
    }

    public Map<Integer, Integer> obtenerCargaPorCocinero(List<Pedido> pedidos, int numCocineros, boolean usarHeuristica) {
        int n = Math.max(1, numCocineros);
        List<Pedido> lista = new ArrayList<>(pedidos);
        if (usarHeuristica) {
            lista.sort(Comparator.comparingInt(Pedido::getTiempoPreparacionMin).reversed()
                    .thenComparingInt(Pedido::getId));
        }
        PriorityQueue<EstadoCocinero> cola = new PriorityQueue<>();
        Map<Integer, EstadoCocinero> mapa = new LinkedHashMap<>();
        for (int i = 1; i <= n; i++) {
            EstadoCocinero c = new EstadoCocinero(i);
            cola.add(c);
            mapa.put(i, c);
        }
        for (Pedido p : lista) {
            EstadoCocinero c = cola.poll();
            c.cargaTotal += p.getTiempoPreparacionMin();
            cola.add(c);
        }
        Map<Integer, Integer> cargas = new HashMap<>();
        for (Map.Entry<Integer, EstadoCocinero> entry : mapa.entrySet()) {
            cargas.put(entry.getKey(), entry.getValue().cargaTotal);
        }
        return cargas;
    }

    private int calcularMakespan(List<EstadoCocinero> cocineros) {
        int max = 0;
        for (EstadoCocinero c : cocineros) {
            if (c.cargaTotal > max) {
                max = c.cargaTotal;
            }
        }
        return max;
    }

    private List<String> formatearCargas(List<EstadoCocinero> cocineros) {
        cocineros.sort(Comparator.comparingInt(c -> c.id));
        List<String> lineas = new ArrayList<>();
        for (EstadoCocinero c : cocineros) {
            lineas.add("  · Cocinero " + c.id + ": " + c.cargaTotal + " min -> " + c.asignados.stream()
                    .map(p -> "#" + p.getId() + "(" + p.getTiempoPreparacionMin() + "m)")
                    .toList());
        }
        return lineas;
    }
}