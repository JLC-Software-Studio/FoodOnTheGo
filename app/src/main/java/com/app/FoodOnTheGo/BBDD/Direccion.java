package com.app.FoodOnTheGo.BBDD;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Clase que representa la tabla de direcciones en la base de datos.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */

@Entity(tableName = "DIRECCION")
public class Direccion {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String UsuarioEmail;
    private String direccion;
    private String ciudad;
    private String codigoPostal;
    private String pais;


    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public void setCodigoPostal(String codigoPostal) {
        this.codigoPostal = codigoPostal;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getUsuarioEmail() {
        return UsuarioEmail;
    }

    public void setUsuarioEmail(String UsuarioEmail) {
        this.UsuarioEmail = UsuarioEmail;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }



}
