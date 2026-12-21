package com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI;

import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.PermisoEntitie;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;


public interface PermisoInterface {

    // |===========| Metodos de tipo: GET |===========|

    //Metodo que sirve para traer todos los permisos de autorización respectivamente.
    @GET("api/obtenerPermisos/{correo}")
    Call<PermisoEntitie> obtenerPermisos (@Path("correo") String correo,
                                          @Query("tokenAcceso") String tokenAcceso,
                                          @Query("tokenRefrescado") String tokenRefrescado);



    // |===========| Metodos de tipo: PUT |===========|

    //Metodo que sirve para actualizar un permiso de autorización respectivamente.
    @Headers("Content-Type: application/json")
    @PUT("api/actualizarPermisos")
    Call<Boolean> actualizarPermisos(@Body PermisoEntitie permisoEntitie,
                                     @Query("correoUsuario") String correoUsuario,
                                     @Query("tokenAcceso") String tokenAcceso,
                                     @Query("tokenRefrescado") String tokenRefrescado);
}
