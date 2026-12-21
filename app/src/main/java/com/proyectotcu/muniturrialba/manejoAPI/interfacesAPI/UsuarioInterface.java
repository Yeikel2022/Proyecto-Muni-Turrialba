package com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI;

import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.ExtensionUsuarioEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.JWTEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.UsuarioEntitie;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;


public interface UsuarioInterface {

    // |===========| Metodos de tipo: GET |===========|

    //Metodo que sirve para traer el usuario deseado(a), por medio del correo electrónico.
    @GET("api/obtenerUsuario/{correo}")
    Call<UsuarioEntitie> obtenerUsuario (@Path("correo") String correo,
                                         @Query("tokenAcceso") String tokenAcceso,
                                         @Query("tokenRefrescado") String tokenRefrescado);


    //Metodo que sirve para obtener el código QR para el carnet virtual respectivamente.
    @GET("api/obtenerQR")
    Call<String> obtenerCodigoQR(@Query("nombre") String nombre,
                                 @Query("apellidos") String apellidos,
                                 @Query("correo")String correo,
                                 @Query("tokenAcceso") String tokenAcceso,
                                 @Query("tokenRefrescado") String tokenRefrescado);



    // |===========| Metodos de tipo: POST |===========|

    //Metodo que sirve para que el usuario(a) pueda iniciar sesión respectivamente.
    @Headers("Content-Type: application/json")
    @POST("api/iniciarSesion")
    Call<JWTEntitie> iniciarSesion(@Body UsuarioEntitie usuarioEntitie,
                                   @Query("respuestaOpcion") Boolean respuestaOpcion);


    //Metodo que sirve para registrar a un nuevo usuario(a) respectivamente.
    @Headers("Content-Type: application/json")
    @POST("api/registrarUsuarios")
    Call<UsuarioEntitie> registrarUsuario(@Body UsuarioEntitie usuarioEntitie);


    //Metodo que sirve para crear un nuevo usuario(a) respectivamente.
    @Headers("Content-Type: application/json")
    @POST("api/crearUsuarios")
    Call<UsuarioEntitie> crearUsuario(@Body UsuarioEntitie usuarioEntitie,
                                      @Query("tokenAcceso") String tokenAcceso,
                                      @Query("tokenRefrescado") String tokenRefrescado);


    //Metodo que sirve para enviar el correo electrónico del usuario(a) respectivamente.
    @Headers("Content-Type: application/json")
    @POST("api/enviarCorreo/{correo}")
    Call<Boolean> enviarCorreo(@Path("correo") String correo);


    //Metodo que sirve para enviar el código de recuperación respectivamente.
    @Headers("Content-Type: application/json")
    @POST("api/validarCodigo/{codigo}")
    Call<Boolean> enviarCodigo(@Path("codigo") String codigo);



    // |===========| Metodos de tipo: PUT |===========|

    //Metodo que sirve para que el usuario(a) pueda actualizar la contraseña respectivamente.
    @Headers("Content-Type: application/json")
    @PUT("api/actualizarContraseña")
    Call<Boolean> actualizarContraseña(@Body ExtensionUsuarioEntitie extensionUsuarioEntitie);


    //Metodo que sirve para que el usuario(a) pueda cambiar la imagen de perfil respectivamente.
    @Multipart
    @PUT("api/cambiarFoto")
    Call<Boolean> cambiarFotoPerfil(@Part MultipartBody.Part foto,
                                    @Query("tokenAcceso") String tokenAcceso,
                                    @Query("tokenRefrescado") String tokenRefrescado);


    //Metodo que sirve para actualizar el usuario(a) respectivamente.
    @Headers("Content-Type: application/json")
    @PUT("api/actualizarUsuario")
    Call<Boolean> actualizarUsuario(@Body UsuarioEntitie usuarioEntitie,
                                    @Query("cedula") String cedula,
                                    @Query("correoElectronico") String correoElectronico,
                                    @Query("tokenAcceso") String tokenAcceso,
                                    @Query("tokenRefrescado") String tokenRefrescado);


    //Metodo que sirve para actualizar el token del usuario(a) respectivamente.
    @Headers("Content-Type: application/json")
    @PUT("api/actualizarToken")
    Call<Boolean> actualizarTokenUsuario(@Query("tokenAcceso") String tokenAcceso,
                                         @Query("tokenRefrescado") String tokenRefrescado);
}
