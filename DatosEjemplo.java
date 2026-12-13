package restaurante;

import java.util.ArrayList;
import java.util.List;

public class DatosEjemplo {

    public static List<PlatoCatalogo> crearCatalogo() {
        List<PlatoCatalogo> menu = new ArrayList<>();
        menu.add(new PlatoCatalogo("Bacalao Al Horno", "Principales", "Pescados", 16.00, 18, "pescado"));
        menu.add(new PlatoCatalogo("Brochetas De Pollo", "Principales", "Aves", 13.00, 14, "brocheta"));
        menu.add(new PlatoCatalogo("Burrito De Ternera", "Principales", "Carnes", 11.90, 11, "burrito"));
        menu.add(new PlatoCatalogo("Chuleta De Cerdo", "Principales", "Carnes", 15.60, 17, "carne"));
        menu.add(new PlatoCatalogo("Chuletón", "Principales", "Carnes", 24.00, 25, "carne"));
        menu.add(new PlatoCatalogo("Costillas BBQ", "Principales", "Carnes", 16.50, 22, "carne"));
        menu.add(new PlatoCatalogo("Costillas De Cordero", "Principales", "Carnes", 20.00, 24, "carne"));
        menu.add(new PlatoCatalogo("Entrecot", "Principales", "Carnes", 19.00, 20, "carne"));

        menu.add(new PlatoCatalogo("Fajitas De Pollo", "Principales", "Aves", 14.20, 13, "burrito"));
        menu.add(new PlatoCatalogo("Filete A La Parrilla", "Principales", "Carnes", 18.00, 19, "carne"));
        menu.add(new PlatoCatalogo("Hamburguesa Clásica", "Principales", "Hamburguesas", 12.00, 12, "hamburguesa"));
        menu.add(new PlatoCatalogo("Hamburguesa De Pollo", "Principales", "Hamburguesas", 12.40, 12, "hamburguesa"));
        menu.add(new PlatoCatalogo("Hamburguesa Veggie", "Principales", "Hamburguesas", 11.50, 10, "hamburguesa"));
        menu.add(new PlatoCatalogo("Kebab", "Principales", "Carnes", 10.80, 9, "burrito"));
        menu.add(new PlatoCatalogo("Parrillada Mixta", "Principales", "Carnes", 19.50, 26, "carne"));
        menu.add(new PlatoCatalogo("Pescado Con Patatas", "Principales", "Pescados", 13.50, 15, "pescado"));

        menu.add(new PlatoCatalogo("Pollo A La Parrilla", "Principales", "Aves", 14.00, 16, "brocheta"));
        menu.add(new PlatoCatalogo("Pollo Asado", "Principales", "Aves", 13.80, 21, "brocheta"));
        menu.add(new PlatoCatalogo("Pollo Frito", "Principales", "Aves", 13.20, 12, "brocheta"));
        menu.add(new PlatoCatalogo("Pulpo A La Plancha", "Entrantes", "Pescados", 18.50, 16, "pescado"));
        menu.add(new PlatoCatalogo("Quesadilla", "Entrantes", "Carnes", 11.60, 10, "burrito"));
        menu.add(new PlatoCatalogo("Risotto De Champiñones", "Pasta", "Carnes", 15.20, 18, "pasta"));
        menu.add(new PlatoCatalogo("Salmón A La Parrilla", "Principales", "Pescados", 17.80, 15, "pescado"));
        menu.add(new PlatoCatalogo("Tarta De Queso", "Postres", "Todas", 6.50, 5, "postre"));
        return menu;
    }

    public static List<Pedido> crearPedidosIniciales() {
        List<Pedido> lista = new ArrayList<>();
        lista.add(new Pedido(101, "Mesa 1", "Hamburguesa Clásica", 2, 12));
        lista.add(new Pedido(102, "Mesa 3", "Chuletón", 1, 25));
        lista.add(new Pedido(103, "Mesa 5", "Hamburguesa Clásica", 3, 12));
        lista.add(new Pedido(104, "Mesa 2", "Salmón A La Parrilla", 1, 15));
        lista.add(new Pedido(105, "Mesa 6", "Hamburguesa Clásica", 2, 12));
        lista.add(new Pedido(106, "Mesa 4", "Parrillada Mixta", 1, 26));
        lista.add(new Pedido(107, "Mesa 7", "Risotto De Champiñones", 1, 18));
        lista.add(new Pedido(108, "Mesa 8", "Costillas BBQ", 1, 22));
        return lista;
    }
}