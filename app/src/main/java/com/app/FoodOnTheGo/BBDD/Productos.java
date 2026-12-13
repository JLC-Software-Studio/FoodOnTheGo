package com.app.FoodOnTheGo.BBDD;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Clase que representa la tabla de productos en la base de datos.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */

@Entity(tableName = "PRODUCTOS")

public class Productos {

        @PrimaryKey(autoGenerate = true)
        @ColumnInfo(name = "idProducto")
        private int idProducto; // Clave primaria INTEGER autoincremental

        @ColumnInfo(name = "nombre")
        private String nombre;

        @ColumnInfo(name = "precio")
        private double precio;

        @ColumnInfo(name = "descripcion")
        private String descripcion;

        @ColumnInfo(name = "imagen")
        private String imagen;

        @ColumnInfo(name = "cantidad")
        private int cantidad;

        @ColumnInfo(name = "esFavorito")
        private boolean esFavorito;

        @ColumnInfo(name = "enCarrito")
        private boolean enCarrito;

    // Constructor
    public Productos(String nombre, double precio, String descripcion, String imagen, int cantidad) {
        this.nombre = nombre;
        this.precio = precio;
        this.descripcion = descripcion;
        this.imagen = imagen;
        this.cantidad = cantidad;
        this.esFavorito = false;
        this.enCarrito = false;
    }

        // Getters y Setters

        public int getIdProducto() {
            return idProducto;
        }

        public void setIdProducto(int idProducto) {
            this.idProducto = idProducto;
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

        public String getImagen() {
            return imagen;
        }

        public void setImagen(String imagen) {
            this.imagen = imagen;
        }

        public int getCantidad() {
            return cantidad;
        }

        public void setCantidad(int cantidad) {
            this.cantidad = cantidad;
        }

        public boolean isEsFavorito() {
        return esFavorito;
        }
        public void setEsFavorito(boolean esFavorito) {
        this.esFavorito = esFavorito;
        }
        public boolean isEnCarrito() {
        return enCarrito;
        }
         public void setEnCarrito(boolean enCarrito) {
        this.enCarrito = enCarrito;
        }
    }
