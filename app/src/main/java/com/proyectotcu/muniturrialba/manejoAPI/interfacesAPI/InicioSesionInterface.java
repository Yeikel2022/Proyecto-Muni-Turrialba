package com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI;

import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.ExtensionInicioSesionEntitie;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;


public interface InicioSesionInterface {

    // |===========| Metodos de tipo: GET |===========|

    //Metodo que sirve para traer todos los inicios de sesión que realizaron los usuarios(as) respectivamente.
    @GET("api/obtenerIniciosSesion")
    Call<List<ExtensionInicioSesionEntitie>> obtenerSesionUsuarios(@Query("tokenAcceso") String tokenAcceso,
                                                                   @Query("tokenRefrescado") String tokenRefrescado);
}
