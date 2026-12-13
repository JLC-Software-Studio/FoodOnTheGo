package com.app.FoodOnTheGo.Producto;

import java.io.Serializable;

/**
 * Clase que representa un producto en la aplicación.
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 */
public class Articulo implements Serializable {
    private int idOferta;
    private String nombre;
    private double precio;
    private String descripcion;
    private int imagen;
    private boolean favorito;
    private String codigoDescuento;
    private int cantidad;
    private boolean enCarrito;
    private String imagenUri; // Campo para gestionar la URI de la imagen

    /**
     * Constructor para crear un producto con todos los atributos.
     */
    public Articulo(int idOferta, String nombre, double precio, String descripcion, int imagen) {
        this.idOferta = idOferta;
        this.nombre = nombre;
        this.precio = precio;
        this.descripcion = descripcion;
        this.imagen = imagen;
        this.favorito = false;
        this.codigoDescuento = "";
        this.cantidad = 1;
        this.enCarrito = false; // Inicializar enCarrito en false
        this.imagenUri = ""; // Inicializar imagenUri como cadena vacía
    }

    // Constructor de copia
    public Articulo(Articulo otroArticulo) {
        this.idOferta = otroArticulo.idOferta;
        this.nombre = otroArticulo.nombre;
        this.precio = otroArticulo.precio;
        this.descripcion = otroArticulo.descripcion;
        this.imagen = otroArticulo.imagen;
        this.favorito = otroArticulo.favorito;
        this.codigoDescuento = otroArticulo.codigoDescuento;
        this.cantidad = otroArticulo.cantidad;
        this.enCarrito = otroArticulo.enCarrito;
        this.imagenUri = otroArticulo.imagenUri;
    }

    // Constructor vacío para deserialización
    public Articulo() {}

    // Getters y Setters
    public int getIdOferta() {
        return idOferta;
    }

    public void setIdOferta(int idOferta) {
        this.idOferta = idOferta;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getImagen() {
        return imagen;
    }

    public void setImagen(int imagen) {
        this.imagen = imagen;
    }

    public boolean isFavorito() {
        return favorito;
    }

    public void setFavorito(boolean favorito) {
        this.favorito = favorito;
    }

    public String getCodigoDescuento() {
        return codigoDescuento;
    }

    public void setCodigoDescuento(String codigoDescuento) {
        this.codigoDescuento = codigoDescuento;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public boolean isEnCarrito() {
        return enCarrito;
    }

    public void setEnCarrito(boolean enCarrito) {
        this.enCarrito = enCarrito;
    }

    public String getImagenUri() {
        return imagenUri;
    }

    public void setImagenUri(String imagenUri) {
        this.imagenUri = imagenUri;
    }
}
