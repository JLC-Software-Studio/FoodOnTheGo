package com.app.FoodOnTheGo.BBDD;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Clase que representa a la tabla de usuarios en la base de datos.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */
//@Entity: Indica que esta clase es una entidad de la base de datos

@Entity(tableName = "USUARIOS")
public class Usuario {
    @NonNull
    @PrimaryKey
    private String dniUsuario;
    private String nombre;
    private String email;
    private String telefono;
    private String password;
    private String direccion;
    private int puntosTotales;
    private boolean primerInicio;
    private String rol;

    // Constructor vacío necesario para Room
    public Usuario() {
    }

    // Constructor con todos los parámetros
    public Usuario(String dniUsuario, String nombre, String email, String telefono, String password,
                   String direccion, int puntosTotales, boolean primerInicio, String rol) {
        this.dniUsuario = dniUsuario;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.password = password;
        this.direccion = direccion;
        this.puntosTotales = puntosTotales;
        this.primerInicio = primerInicio;
        this.rol = rol;
    }

    // Getters y setters
    public String getDniUsuario() { return dniUsuario; }
    public void setDniUsuario(String dniUsuario) { this.dniUsuario = dniUsuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public int getPuntosTotales() { return puntosTotales; }
    public void setPuntosTotales(int puntosTotales) { this.puntosTotales = puntosTotales; }

    public boolean isPrimerInicio() { return primerInicio; }
    public void setPrimerInicio(boolean primerInicio) { this.primerInicio = primerInicio; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
