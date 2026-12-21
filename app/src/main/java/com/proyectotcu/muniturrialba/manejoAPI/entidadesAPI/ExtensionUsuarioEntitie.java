package com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ExtensionUsuarioEntitie {
    @SerializedName("correo_Electronico")
    @Expose
    private String correo_Electronico;

    @SerializedName("contraseña")
    @Expose
    private String contraseña;

    @SerializedName("respuesta")
    @Expose
    private Boolean respuesta;


    public ExtensionUsuarioEntitie(String correo_Electronico, String contraseña) {
        this.correo_Electronico = correo_Electronico;
        this.contraseña = contraseña;
    }


    public String getCorreo_Electronico() {
        return correo_Electronico;
    }

    public void setCorreo_Electronico(String correo_Electronico) {
        this.correo_Electronico = correo_Electronico;
    }

    public String getContraseña() {
        return contraseña;
    }

    public void setContraseña(String contraseña) {
        this.contraseña = contraseña;
    }

    public Boolean getRespuesta() {
        return respuesta;
    }

    public void setRespuesta(Boolean respuesta) {
        this.respuesta = respuesta;
    }
}
