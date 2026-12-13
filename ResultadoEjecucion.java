package restaurante;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResultadoEjecucion {
    private final List<Pedido> pedidosResultado;
    private final List<String> trazaPasos = new ArrayList<>();
    private final String resumen;
    private final int operaciones;
    private final int tiempoTotalMin;
    private final long tiempoNano;

    public ResultadoEjecucion(List<Pedido> pedidosResultado, String resumen, int operaciones, int tiempoTotalMin, long tiempoNano) {
        this.pedidosResultado = pedidosResultado != null ? pedidosResultado : Collections.emptyList();
        this.resumen = resumen;
        this.operaciones = operaciones;
        this.tiempoTotalMin = tiempoTotalMin;
        this.tiempoNano = tiempoNano;
    }

    public void agregarPaso(String paso) {
        trazaPasos.add(paso);
    }

    public List<Pedido> getPedidosResultado() {
        return pedidosResultado;
    }

    public List<String> getTrazaPasos() {
        return trazaPasos;
    }

    public String getResumen() {
        return resumen;
    }

    public int getOperaciones() {
        return operaciones;
    }

    public int getTiempoTotalMin() {
        return tiempoTotalMin;
    }

    public long getTiempoNano() {
        return tiempoNano;
    }
}