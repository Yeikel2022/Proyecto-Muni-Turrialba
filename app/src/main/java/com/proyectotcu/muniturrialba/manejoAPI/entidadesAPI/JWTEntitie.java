package com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class JWTEntitie {
    @SerializedName("tokenAcceso")
    @Expose
    private String TokenAcceso;

    @SerializedName("tokenRefrescado")
    @Expose
    private String TokenRefrescado;


    public JWTEntitie() {
    }


    public String getTokenAcceso() {
        return TokenAcceso;
    }

    public void setTokenAcceso(String Token) {
        this.TokenAcceso = Token;
    }

    public String getTokenRefrescado() {
        return TokenRefrescado;
    }

    public void setTokenRefrescado(String tokenRefrescado) {
        TokenRefrescado = tokenRefrescado;
    }
}
