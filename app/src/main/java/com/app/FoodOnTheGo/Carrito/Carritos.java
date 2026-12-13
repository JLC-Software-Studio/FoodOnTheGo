package com.app.FoodOnTheGo.Carrito;

import com.app.FoodOnTheGo.Producto.Articulo;

import java.util.ArrayList;
import java.util.List;

/**
 * Actividad 2: Carrito de compras
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */

public class Carritos {

    private static Carritos instance;
    private List<Articulo> articulos;

    private Carritos() {
        articulos = new ArrayList<>();
    }

    public static synchronized Carritos getInstance() {
        if (instance == null) {
            instance = new Carritos();
        }
        return instance;
    }

    /**
     * Añade un articulo al carrito.
     *
     * @param articulo
     */
    public void addProducto(Articulo articulo) {
        boolean productoExiste = false;
        for (Articulo p : articulos) {
            if (p.getIdOferta() == articulo.getIdOferta()) {
                p.setCantidad(p.getCantidad() + 1);
                productoExiste = true;
                break;
            }
        }
        if (!productoExiste) {
            articulos.add(articulo);
        }
    }

    /**
     * Elimina un articulo del carrito.
     *
     * @param articulo
     */
    public void removeProducto(Articulo articulo) {
        for (Articulo p : articulos) {
            if (p.getIdOferta() == articulo.getIdOferta()) {
                if (p.getCantidad() > 1) {
                    p.setCantidad(p.getCantidad() - 1);
                } else {
                    articulos.remove(p);
                }
                break;
            }
        }
    }
    /**
     * Obtiene la lista de articulos en el carrito.
     *
     * @return
     */
    public List<Articulo> getProductos() {
        return articulos;
    }
    /**
     * Vaciar el carrito.
     */
    public void vaciarCarrito() {
        articulos.clear();
    }
}
