package restaurante;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AlgoritmosClasicos {

    private int operaciones;
    private List<String> pasos;

    public ResultadoEjecucion ordenarPorTiempoMergeSort(List<Pedido> origen, boolean ascendente) {
        long inicio = System.nanoTime();
        operaciones = 0;
        pasos = new ArrayList<>();

        List<Pedido> copia = new ArrayList<>(origen);
        pasos.add("Inicio Merge Sort (" + (ascendente ? "menor a mayor tiempo" : "mayor a menor tiempo") + ") con " + copia.size() + " pedidos.");
        List<Pedido> ordenada = mergeSort(copia, ascendente, 0);

        long duracion = System.nanoTime() - inicio;
        String resumen = String.format("Ordenación completada (%s). Comparaciones/movimientos: %d | Tiempo CPU: %.3f ms",
                ascendente ? "ASC" : "DESC", operaciones, duracion / 1_000_000.0);

        ResultadoEjecucion res = new ResultadoEjecucion(ordenada, resumen, operaciones, sumarTiempos(ordenada), duracion);
        pasos.forEach(res::agregarPaso);
        return res;
    }

    private List<Pedido> mergeSort(List<Pedido> lista, boolean ascendente, int nivel) {
        operaciones++;
        if (lista.size() <= 1) {
            return lista;
        }
        int medio = lista.size() / 2;
        String indent = "  ".repeat(nivel);
        pasos.add(indent + "Dividir [" + lista.size() + "] en izq (" + medio + ") y der (" + (lista.size() - medio) + ")");

        List<Pedido> izq = mergeSort(new ArrayList<>(lista.subList(0, medio)), ascendente, nivel + 1);
        List<Pedido> der = mergeSort(new ArrayList<>(lista.subList(medio, lista.size())), ascendente, nivel + 1);

        return merge(izq, der, ascendente, indent);
    }

    private List<Pedido> merge(List<Pedido> izq, List<Pedido> der, boolean ascendente, String indent) {
        List<Pedido> fusion = new ArrayList<>();
        int i = 0, j = 0;

        while (i < izq.size() && j < der.size()) {
            operaciones++;
            int tIzq = izq.get(i).getTiempoPreparacionMin();
            int tDer = der.get(j).getTiempoPreparacionMin();
            boolean tomarIzq = ascendente ? (tIzq <= tDer) : (tIzq >= tDer);

            if (tomarIzq) {
                fusion.add(izq.get(i));
                pasos.add(indent + "Mezcla: elige #" + izq.get(i).getId() + " (" + tIzq + " min) frente a #" + der.get(j).getId() + " (" + tDer + " min)");
                i++;
            } else {
                fusion.add(der.get(j));
                pasos.add(indent + "Mezcla: elige #" + der.get(j).getId() + " (" + tDer + " min) frente a #" + izq.get(i).getId() + " (" + tIzq + " min)");
                j++;
            }
        }
        while (i < izq.size()) {
            operaciones++;
            fusion.add(izq.get(i++));
        }
        while (j < der.size()) {
            operaciones++;
            fusion.add(der.get(j++));
        }
        return fusion;
    }

    public ResultadoEjecucion buscarPorTiempoBinaria(List<Pedido> listaOrdenadaAsc, int tiempoObjetivo) {
        long inicio = System.nanoTime();
        operaciones = 0;
        pasos = new ArrayList<>();

        int bajo = 0;
        int alto = listaOrdenadaAsc.size() - 1;
        List<Pedido> encontrados = new ArrayList<>();

        pasos.add("Búsqueda binaria sobre lista ordenada ASC de " + listaOrdenadaAsc.size() + " elementos. Objetivo: " + tiempoObjetivo + " min.");

        while (bajo <= alto) {
            operaciones++;
            int medio = bajo + (alto - bajo) / 2;
            Pedido actual = listaOrdenadaAsc.get(medio);
            int tiempoActual = actual.getTiempoPreparacionMin();

            pasos.add(String.format("Paso %d: rango [%d..%d], medio=%d -> Pedido #%d (%d min)",
                    operaciones, bajo, alto, medio, actual.getId(), tiempoActual));

            if (tiempoActual == tiempoObjetivo) {
                encontrados.add(actual);
                pasos.add("Coincidencia exacta en índice " + medio + ": " + actual);
                // Explorar adyacentes por si hay más pedidos con el mismo tiempo
                int izq = medio - 1;
                while (izq >= bajo && listaOrdenadaAsc.get(izq).getTiempoPreparacionMin() == tiempoObjetivo) {
                    operaciones++;
                    encontrados.add(0, listaOrdenadaAsc.get(izq));
                    izq--;
                }
                int der = medio + 1;
                while (der <= alto && listaOrdenadaAsc.get(der).getTiempoPreparacionMin() == tiempoObjetivo) {
                    operaciones++;
                    encontrados.add(listaOrdenadaAsc.get(der));
                    der++;
                }
                break;
            } else if (tiempoActual < tiempoObjetivo) {
                bajo = medio + 1;
            } else {
                alto = medio - 1;
            }
        }

        long duracion = System.nanoTime() - inicio;
        String resumen = encontrados.isEmpty()
                ? String.format("Sin coincidencias para %d min. Iteraciones: %d | Tiempo CPU: %.3f ms",
                tiempoObjetivo, operaciones, duracion / 1_000_000.0)
                : String.format("Encontrados %d pedido(s) de %d min. Iteraciones: %d | Tiempo CPU: %.3f ms",
                encontrados.size(), tiempoObjetivo, operaciones, duracion / 1_000_000.0);

        ResultadoEjecucion res = new ResultadoEjecucion(encontrados, resumen, operaciones, sumarTiempos(encontrados), duracion);
        pasos.forEach(res::agregarPaso);
        return res;
    }

    public ResultadoEjecucion detectarPlatoMayoritario(List<Pedido> pedidos) {
        long inicio = System.nanoTime();
        operaciones = 0;
        pasos = new ArrayList<>();

        // Expandimos cada unidad de plato para evaluar el elemento mayoritario real por raciones
        List<String> unidades = new ArrayList<>();
        Map<String, Integer> conteoReal = new HashMap<>();

        for (Pedido p : pedidos) {
            String plato = p.getPlatoPrincipal();
            conteoReal.put(plato, conteoReal.getOrDefault(plato, 0) + p.getCantidadPlatos());
            for (int c = 0; c < p.getCantidadPlatos(); c++) {
                operaciones++;
                unidades.add(plato);
            }
        }

        pasos.add("Total de raciones evaluadas: " + unidades.size() + " (umbral estricto > " + (unidades.size() / 2) + ").");

        String candidato = null;
        int contador = 0;

        for (String plato : unidades) {
            operaciones++;
            if (contador == 0) {
                candidato = plato;
                contador = 1;
                pasos.add("Nuevo candidato: '" + candidato + "' (contador=1)");
            } else if (candidato.equals(plato)) {
                contador++;
                pasos.add("Refuerzo candidato '" + candidato + "' -> contador=" + contador);
            } else {
                contador--;
                pasos.add("Cancelación frente a '" + plato + "' -> contador=" + contador);
            }
        }

        int frecuenciaCandidato = candidato != null ? conteoReal.getOrDefault(candidato, 0) : 0;
        boolean esMayoritario = candidato != null && frecuenciaCandidato > unidades.size() / 2;

        String conclusion = esMayoritario
                ? String.format("PLATO MAYORITARIO: '%s' (%d de %d raciones, %.1f%%)",
                candidato, frecuenciaCandidato, unidades.size(), (frecuenciaCandidato * 100.0) / unidades.size())
                : String.format("NO hay plato mayoritario estricto (>50%%). Candidato final: '%s' con %d/%d raciones.",
                candidato, frecuenciaCandidato, unidades.size());

        pasos.add("Verificación final: " + conclusion);

        long duracion = System.nanoTime() - inicio;
        String resumen = conclusion + String.format(" | Operaciones: %d | Tiempo CPU: %.3f ms",
                operaciones, duracion / 1_000_000.0);

        ResultadoEjecucion res = new ResultadoEjecucion(pedidos, resumen, operaciones, sumarTiempos(pedidos), duracion);
        pasos.forEach(res::agregarPaso);
        return res;
    }

    private int sumarTiempos(List<Pedido> lista) {
        int total = 0;
        for (Pedido p : lista) {
            total += p.getTiempoPreparacionMin();
        }
        return total;
    }
}
