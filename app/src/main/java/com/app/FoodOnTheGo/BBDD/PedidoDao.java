package com.app.FoodOnTheGo.BBDD;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.time.LocalDate;
import java.util.List;

/**
 * Interfaz que define los métodos para interactuar con la tabla de pedidos en la base de datos.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */

@Dao
public interface PedidoDao {
    @Insert
    void insertPedido(Pedido pedido);

    @Query("SELECT * FROM PEDIDOS WHERE UsuarioEmail = :UsuarioEmail")
    List<Pedido> ObtenerPedidosPorEmail(String UsuarioEmail);

    // Método para obtener todos los pedidos
    @Query("SELECT * FROM PEDIDOS")
    List<Pedido> ObtenerTodosLosPedidos();

    @Query("SELECT * FROM PEDIDOS WHERE fecha = :fecha")
    List<Pedido> obtenerPedidosPorFecha(LocalDate fecha);

}
