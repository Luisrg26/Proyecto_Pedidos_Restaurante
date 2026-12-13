package restaurante;

public class PlatoCatalogo {
    private final String nombre;
    private final String categoria;    // Principales, Entrantes, Pasta, Postres
    private final String subcategoria; // Carnes, Pescados, Hamburguesas, Aves, Todas
    private final double precio;
    private final int tiempoMin;
    private final String iconoTipo;

    public PlatoCatalogo(String nombre, String categoria, String subcategoria, double precio, int tiempoMin, String iconoTipo) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.subcategoria = subcategoria;
        this.precio = precio;
        this.tiempoMin = tiempoMin;
        this.iconoTipo = iconoTipo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getSubcategoria() {
        return subcategoria;
    }

    public double getPrecio() {
        return precio;
    }

    public int getTiempoMin() {
        return tiempoMin;
    }

    public String getIconoTipo() {
        return iconoTipo;
    }
}