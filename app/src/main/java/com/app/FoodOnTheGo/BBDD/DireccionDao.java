package com.app.FoodOnTheGo.BBDD;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * Interfaz que define los métodos para interactuar con la tabla de direcciones en la base de datos.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */

@Dao
public interface DireccionDao {

    @Insert
    void insert(Direccion direccion);

    @Update
    void update(Direccion direccion);

    @Query("DELETE FROM DIRECCION WHERE id = :direccionId")
    void borrarDireccion(int direccionId);

    @Query("SELECT * FROM DIRECCION WHERE UsuarioEmail = :UsuarioEmail")
    List<Direccion> ObtenerDireccionesUsuario(String UsuarioEmail);

    @Query("SELECT * FROM DIRECCION WHERE id = :direccionId LIMIT 1")
    Direccion ObtenerDireccionporId(int direccionId);
}
