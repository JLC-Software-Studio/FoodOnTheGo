package com.app.FoodOnTheGo.BBDD;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

/**
 * Interfaz que define los métodos para interactuar con la tabla de productos en la base de datos.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 *
 */

@Dao
public interface ProductoDao {

    @Insert
    void insertarProducto(Productos productos);

    @Update
    void actualizarProducto(Productos productos);

    @Query("DELETE FROM PRODUCTOS WHERE idProducto = :productoId")
    void eliminarProducto(int productoId);

    @Query("SELECT * FROM PRODUCTOS")
    List<Productos> ObtenerTodoslosProductos();

    @Query("SELECT * FROM PRODUCTOS WHERE idProducto = :productoId LIMIT 1")
    Productos ObtenerProductoporId(int productoId);

    @Query("SELECT * FROM PRODUCTOS WHERE nombre LIKE '%' || :nombre || '%'")
    List<Productos> BuscarProductoporNombre(String nombre);

    // Actualizar el estado de favorito
    @Query("UPDATE productos SET esFavorito = :esFavorito WHERE idProducto = :productoId")
    void actualizarFavorito(int productoId, boolean esFavorito);

    // Actualizar el estado de carrito
    @Query("UPDATE productos SET enCarrito = :enCarrito WHERE idProducto = :productoId")
    void actualizarEstadoCarrito(int productoId, boolean enCarrito);
}
