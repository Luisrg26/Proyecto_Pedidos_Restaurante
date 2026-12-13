package restaurante;

import java.util.Objects;

public class Pedido {
    private final int id;
    private final String mesa;
    private final String platoPrincipal;
    private final int cantidadPlatos;
    private final int tiempoPreparacionMin;

    public Pedido(int id, String mesa, String platoPrincipal, int cantidadPlatos, int tiempoPreparacionMin) {
        this.id = id;
        this.mesa = mesa;
        this.platoPrincipal = platoPrincipal;
        this.cantidadPlatos = Math.max(1, cantidadPlatos);
        this.tiempoPreparacionMin = Math.max(1, tiempoPreparacionMin);
    }

    public int getId() {
        return id;
    }

    public String getMesa() {
        return mesa;
    }

    public String getPlatoPrincipal() {
        return platoPrincipal;
    }

    public int getCantidadPlatos() {
        return cantidadPlatos;
    }

    public int getTiempoPreparacionMin() {
        return tiempoPreparacionMin;
    }

    @Override
    public String toString() {
        return String.format("#%d | %s | %s (x%d) | %d min",
                id, mesa, platoPrincipal, cantidadPlatos, tiempoPreparacionMin);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pedido pedido)) return false;
        return id == pedido.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}