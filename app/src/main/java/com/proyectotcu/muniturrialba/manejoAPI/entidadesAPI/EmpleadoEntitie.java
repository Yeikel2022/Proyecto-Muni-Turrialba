package com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class EmpleadoEntitie {
    @SerializedName("activo")
    @Expose
    private Boolean activo;

    @SerializedName("departamento")
    @Expose
    private String departamento;


    public EmpleadoEntitie(boolean Activo, String Departamento) {
        this.activo = Activo;
        this.departamento = Departamento;
    }


    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }
}
