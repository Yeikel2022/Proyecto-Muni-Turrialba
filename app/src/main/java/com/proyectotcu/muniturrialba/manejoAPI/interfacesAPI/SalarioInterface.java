package com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI;

import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.ExtensionSalarioEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.SalarioEntitie;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Query;


public interface SalarioInterface {

    // |===========| Metodos de tipo: GET |===========|

    //Metodo que sirve para traer todos los salarios de los empleados(as) respectivamente.
    @GET("api/obtenerSalarios")
    Call<List<ExtensionSalarioEntitie>> obtenerSalarios(@Query("tokenAcceso") String tokenAcceso,
                                                        @Query("tokenRefrescado") String tokenRefrescado);



    // |===========| Metodos de tipo: POST |===========|

    //Metodo que sirve para crear un nuevo salario de un empleado(a) respectivamente.
    @Headers("Content-Type: application/json")
    @POST("api/crearSalarios")
    Call<SalarioEntitie> crearSalarios(@Body SalarioEntitie salarioEntitie,
                                       @Query("cedulaUsuario") String cedulaUsuario,
                                       @Query("tokenAcceso") String tokenAcceso,
                                       @Query("tokenRefrescado") String tokenRefrescado);



    // |===========| Metodos de tipo: PUT |===========|

    //Metodo que sirve para actualizar un salario de un empleado(a) respectivamente.
    @Headers("Content-Type: application/json")
    @PUT("api/actualizarSalarios")
    Call<Boolean> actualizarSalarios(@Body SalarioEntitie salarioEntitie,
                                     @Query("cedulaUsuario") String cedulaUsuario,
                                     @Query("tokenAcceso") String tokenAcceso,
                                     @Query("tokenRefrescado") String tokenRefrescado);



    // |===========| Metodos de tipo: DELETE |===========|

    //Metodo que sirve para eliminar un salario de un empleado(a) respectivamente.
    @Headers("Content-Type: application/json")
    @DELETE("api/eliminarSalarios")
    Call<Boolean> eliminarSalarios(@Query("cedulaUsuario") String cedulaUsuario,
                                   @Query("tokenAcceso") String tokenAcceso,
                                   @Query("tokenRefrescado") String tokenRefrescado);
}
