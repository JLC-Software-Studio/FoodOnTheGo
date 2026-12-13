package com.app.FoodOnTheGo.BBDD;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * Interfaz que define los métodos para interactuar con la tabla de usuarios en la base de datos.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */

@Dao
public interface UsuarioDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(Usuario usuario);

    @Delete
    void deleteUsuario(Usuario Usuario);

    @Query("SELECT * FROM USUARIOS WHERE rol = 'empleado'")
    List<Usuario> ObtenerTodosLosEmpleados();

    @Query("DELETE FROM USUARIOS WHERE email = :email")
    void eliminarUsuarioPorEmail(String email);

    @Query("SELECT * FROM USUARIOS WHERE email = :email AND password = :password LIMIT 1")
    Usuario ObtenerUsuarios(String email, String password);

    @Query("SELECT * FROM USUARIOS WHERE email = :email LIMIT 1")
    Usuario ObtenerUsuarioPorEmail(String email);

    @Query("SELECT * FROM USUARIOS WHERE rol != 'admin' AND rol != 'empleado'")
    List<Usuario> ObtenerTodosLosClientes();

    @Query("SELECT * FROM USUARIOS WHERE dniUsuario = :dniUsuario LIMIT 1")
    Usuario ObtenerUsuarioPorDni(String dniUsuario);

    @Update
    void update(Usuario Usuario);


}
