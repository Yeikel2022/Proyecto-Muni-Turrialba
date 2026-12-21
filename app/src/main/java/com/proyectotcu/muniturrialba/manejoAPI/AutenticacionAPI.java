package com.proyectotcu.muniturrialba.manejoAPI;

import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;


public class AutenticacionAPI implements Interceptor {

    //Variables globales para esta clase.
    private SharedPreferences archivoXML_Compartido;
    private static Boolean permisoSesion;


    /* Este constructor nos sirve para que cuando se inicie una instancia de esta clase, se pase -
     * por parámetro el archivo XML que contiene los tokens y el permiso para mantener la sesión.
     *
     * Además, también nos permitira acceder más facilmente a las variables: "archivoXML_Compartido" -
     * y "permisoSesion", desde otros métodos dentro de esta misma clase respectivamente. */
    public AutenticacionAPI(SharedPreferences archivoXML_Parametrizado, Boolean permisoParametrizado) {
        this.archivoXML_Compartido = archivoXML_Parametrizado;
        this.permisoSesion = permisoParametrizado;
    }


    /* Es un metodo (que ya lo contiene la interfaz: Interceptor) que consiste en capturar la solicitud -
     * HTTP que se le esta haciendo al servidor (o en este caso el API), y luego, si existe un token de -
     * acceso o un token refrescado, lo que pasaria es que creara un header que contendra los aspectos -
     * necesarios para poder autenticarse al servidor. Esto gracias a la variable: "solicitudModificada", -
     * el cual servira para construir y colocar ese header con el token respectivo. */
    @NonNull
    @Override
    public Response intercept (@NonNull Chain chain) throws IOException {

        /* Son unas variables de texto que serviran para poder obtener los tokens de acceso y el refrescado -
         * que habiamos guardado en el archivo XML: "Archivo_Autenticacion", y si no, entonces la variable -
         * guardaria un nulo por defecto. */
        String resultadoTokenAcceso = archivoXML_Compartido.getString("JWT_tokenAcceso", null);
        String resultadoTokenRefrescado = archivoXML_Compartido.getString("JWT_tokenRefrescado", null);

        /* Esta variable consiste en guardar la solicitud original que se estaba realizando, pero se le da -
         * la opción de añadir o modificar algo a dicha solicitud.
         *
         * NOTA: Esto es gracias al comando: "newBuilder()", ya que la solicitud original no se puede cambiar -
         * de forma directa, de ahí que se esta haciendo una copia del mismo y se le añade a dicho comando. */
        Request.Builder solicitudModificada = chain.request().newBuilder();


        /* Si en la variable: "resultadoTokenAcceso" resulta ser distinto a nulo, entonces se -
         * crearia un header con el nombre: Authorization donde se incluira el Bearer (el cual -
         * es necesario) y el token almacenado para poder autenticarse con el API. */
        if(resultadoTokenAcceso != null && permisoSesion == false) {
            solicitudModificada.addHeader("Authorization", "Bearer " + resultadoTokenAcceso);
        }

        /* Si en la variable: "resultadoTokenRefrescado" resulta ser distinto a nulo, entonces se -
         * crearia un header con el nombre: Authorization donde se incluira el Bearer (el cual es -
         * necesario) y el token almacenado para poder autenticarse con el API. */
        if(resultadoTokenRefrescado != null && permisoSesion == true) {
            solicitudModificada.addHeader("Authorization", "Bearer " + resultadoTokenRefrescado);
        }

        //Devuelve la solicitud HTTP:
        return chain.proceed(solicitudModificada.build());
    }
}
