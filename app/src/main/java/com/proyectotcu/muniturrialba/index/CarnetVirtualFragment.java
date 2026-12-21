package com.proyectotcu.muniturrialba.index;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.proyectotcu.muniturrialba.R;
import com.proyectotcu.muniturrialba.manejoAPI.ConexionAPI;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.UsuarioEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.UsuarioInterface;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class CarnetVirtualFragment extends Fragment {

    //Variables globales para esta clase.
    ImageView carnetQR, fotoPerfil, logitoCarnet;
    TextView txtMensaje;

    static Boolean mensajeCarnetVirtual = false;
    protected static Boolean carnetPermitirTokenRefrescado = false;


    //Interfaz que contiene los métodos de la entidad usuario.
    UsuarioInterface usuarioInterface;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_carnet_virtual, container, false);
        fotoPerfil = view.findViewById(R.id.img_carnetFotoPerfil);
        carnetQR = view.findViewById(R.id.img_CarnetQR);

        logitoCarnet = view.findViewById(R.id.img_fotoCarnet);
        txtMensaje = view.findViewById(R.id.txt_MensajeCarnet);

        fotoPerfil.setVisibility(View.INVISIBLE);
        carnetQR.setVisibility(View.INVISIBLE);

        logitoCarnet.setVisibility(View.GONE);
        txtMensaje.setVisibility(View.GONE);

        try {
            /* Aqui lo que se esta haciendo es obtener tanto el token de acceso como del token refrescado, -
             * esto porque se va a necesitar más adelante. Asimismo, el token de acceso se utilizaria para -
             * obtener toda la información que trae del usuario(a), como son: el nombre, los apellidos, el -
             * correo electrónico, el rol y los permisos de autorización respectivamente. */
            SharedPreferences archivoXML = getActivity().getSharedPreferences("Archivo_Autenticacion", Context.MODE_PRIVATE);
            String tokenAccesoGuardado = archivoXML.getString("JWT_tokenAcceso", null);
            String tokenRefrescadoGuardado = archivoXML.getString("JWT_tokenRefrescado", null);

            String[] partesToken = tokenAccesoGuardado.split("\\.");
            String cuerpoToken = new String(Base64.decode(partesToken[1], Base64.URL_SAFE), StandardCharsets.UTF_8);
            JSONObject json = new JSONObject(cuerpoToken);

            String campoNombre = json.optString("nombre");
            String campoApellidos = json.optString("primer_Apellido") + " " + json.optString("segundo_Apellido");
            String campoCorreo = json.optString("correo");
            Integer campoRol = Integer.parseInt(json.optString("rol"));
            Boolean campoPermisoLeer = Boolean.parseBoolean(json.optString("permiso_Leer"));


            /* Aqui lo que se esta haciendo es validar si el usuario(a) tiene el rol: "Moderador", -
             * "Administrador" o "Empleado". */
            if (campoRol == 1 || campoRol == 2 || campoRol == 3) {

                /* Una vez hecho eso, lo que seguiria seria validar los permisos del usuario(a) que -
                 * ha iniciado sesión. Y, si luego de eso, la respuesta que trae es un 5, entonces -
                 * quiere decir que si esta autorizado(a) para acceder al carnet virtual. */
                Integer respuestaPermisos = ValidarPermisos(campoPermisoLeer);
                if (respuestaPermisos == 5) {
                    carnetQR.setVisibility(View.VISIBLE);
                    fotoPerfil.setVisibility(View.VISIBLE);
                    MostrarQR(campoNombre, campoApellidos, campoCorreo, tokenAccesoGuardado, tokenRefrescadoGuardado);
                }
            }

        } catch (Exception error) {
            fotoPerfil.setVisibility(View.GONE);
            carnetQR.setVisibility(View.GONE);

            logitoCarnet.setVisibility(View.VISIBLE);
            txtMensaje.setVisibility(View.VISIBLE);

            logitoCarnet.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible visualizar su carnet virtual en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }

        return view;
    }


    /* Metodo que sirve para mostrar el código QR del usuario(a) dentro de la aplicación -
     * móvil respectivamente. */
    private void MostrarQR(String nombreUsuario, String apellidosUsuario, String correoUsuario,
                           String tokenAcceso, String tokenRefrescado) {

        /* Aqui lo que se valida es si el usuario(a) puede usar o no el token refrescado, de -
         * forma que asi se pueda tener un buen manejo en cuanto al uso de los tokens, ya que -
         * como tal el que se debe de usar en primera instancia es el token de acceso. */
        if(carnetPermitirTokenRefrescado == false) {
            usuarioInterface = ConexionAPI.Conexion_API(getActivity(), false);

        } else {
            usuarioInterface = ConexionAPI.Conexion_API(getActivity(), true);
        }

        /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para obtener el código QR -
         * del usuario(a) desde el API. */
        Call<String> codigoQR = usuarioInterface.obtenerCodigoQR(nombreUsuario, apellidosUsuario, correoUsuario,
                tokenAcceso, tokenRefrescado);

        codigoQR.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                if (response.isSuccessful()) {
                    /* Aqui lo que se está haciendo es colocar el código QR dentro de la pantalla del carnet -
                     * virtual, pero si sucede alguna situación, entonces se pondra un logo por defecto. */
                    try {
                        String CodigoQR = response.body().toString().trim();
                        byte[] lista = Base64.decode(CodigoQR, Base64.DEFAULT);
                        Bitmap mapeo = BitmapFactory.decodeByteArray(lista, 0, lista.length);

                        carnetQR.setImageBitmap(mapeo);
                    } catch (Exception error) {
                        carnetQR.setImageResource(R.drawable.icono_carnet_virtual);
                    }

                    /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para obtener la información -
                     * del usuario(a) desde el API. */
                    Call<UsuarioEntitie> usuario = usuarioInterface.obtenerUsuario(correoUsuario, tokenAcceso, tokenRefrescado);

                    usuario.enqueue(new Callback<UsuarioEntitie>() {
                        @Override
                        public void onResponse(Call<UsuarioEntitie> call, Response<UsuarioEntitie> response) {
                            if (response.isSuccessful()) {
                                /* Aqui lo que se está haciendo es colocar la imagen del perfil, pero siempre -
                                 * y cuando el usuario(a) haya colocado una imagen, si no entonces en su lugar -
                                 * se pondra un logo de perfil por defecto.
                                 *
                                 * Esto es asi porque en el registro no se pide una imagen como tal, de ahi que -
                                 * se pone aqui un try catch para detectar si esta nulo la imagen. */
                                try {
                                    String FotoPerfil = response.body().getImagen_Perfil().toString().trim();
                                    byte[] lista = Base64.decode(FotoPerfil, Base64.DEFAULT);
                                    Bitmap mapeo = BitmapFactory.decodeByteArray(lista, 0, lista.length);

                                    fotoPerfil.setImageBitmap(mapeo);
                                } catch (Exception error) {
                                    fotoPerfil.setImageResource(R.drawable.icono_perfil_logo);
                                }
                            } else {
                                try {
                                    /* Esto permite leer el error del Body, de modo -
                                     * que sirva en el debug. */
                                    String error = response.errorBody().string();
                                    int errorRaw = response.raw().code();

                                    if(errorRaw == 401) {
                                        error = " Se finalizo la sesión de su cuenta.";
                                    }

                                    if(errorRaw == 404) {
                                        error = " No se pudo obtener el usuario(a).";
                                    }

                                    fotoPerfil.setVisibility(View.GONE);
                                    carnetQR.setVisibility(View.GONE);

                                    logitoCarnet.setVisibility(View.VISIBLE);
                                    txtMensaje.setVisibility(View.VISIBLE);

                                    logitoCarnet.setImageResource(R.drawable.icono_contenido_no_disponible);
                                    txtMensaje.setText(getString(R.string.ErrorFragment));

                                    AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                                    construirAlerta.setIcon(R.drawable.icono_error);
                                    construirAlerta.setMessage("Pero en este momento no es posible ver la información debido a que:" + error.replace('"', ' ') + "\n\nPor favor, intentelo de nuevo.")
                                            .setTitle("¡Lo sentimos!");

                                    construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {}});

                                    AlertDialog ejecutarMensaje = construirAlerta.create();
                                    ejecutarMensaje.show();

                                    /* Este sirve solo para el logcat:
                                     * System.out.println(error); */
                                } catch (Exception error) {
                                    /* El printStackTrace(), sirve para aspectos de depuración.
                                     * Esto debido a que ayuda a entender donde y porque ocurrio -
                                     * un error durante la ejecución del proyecto. En este caso -
                                     * las excepciones respectivamente.
                                     *
                                     * error.printStackTrace(); */
                                    fotoPerfil.setVisibility(View.GONE);
                                    carnetQR.setVisibility(View.GONE);

                                    logitoCarnet.setVisibility(View.VISIBLE);
                                    txtMensaje.setVisibility(View.VISIBLE);

                                    logitoCarnet.setImageResource(R.drawable.icono_contenido_no_disponible);
                                    txtMensaje.setText(getString(R.string.ErrorFragment));

                                    AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                                    construirAlerta.setIcon(R.drawable.icono_error);
                                    construirAlerta.setMessage("Pero no es posible visualizar la información en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                                            .setTitle("¡Lo sentimos!");

                                    construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {}});

                                    AlertDialog ejecutarMensaje = construirAlerta.create();
                                    ejecutarMensaje.show();
                                }
                            }
                        }


                        @Override
                        public void onFailure(Call<UsuarioEntitie> call, Throwable t) {
                            /* Sirve para ver en que fallo, el usuario(a) no lo debe ver:
                             * Toast.makeText(getActivity(), t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                            fotoPerfil.setVisibility(View.GONE);
                            carnetQR.setVisibility(View.GONE);

                            logitoCarnet.setVisibility(View.VISIBLE);
                            txtMensaje.setVisibility(View.VISIBLE);

                            logitoCarnet.setImageResource(R.drawable.icono_contenido_no_disponible);
                            txtMensaje.setText(getString(R.string.ErrorFragment));

                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero no es posible visualizar la información en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                                    .setTitle("¡Lo sentimos!");

                            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {}});

                            AlertDialog ejecutarMensaje = construirAlerta.create();
                            ejecutarMensaje.show();
                        }
                    });

                } else {
                    try {
                        /* Esto permite leer el error del Body, de modo -
                         * que sirva en el debug. */
                        String error = response.errorBody().string();
                        int errorRaw = response.raw().code();

                        if(errorRaw == 401) {
                            carnetPermitirTokenRefrescado = true;
                            error = " Se finalizo la sesión de su cuenta.";
                        }

                        fotoPerfil.setVisibility(View.GONE);
                        carnetQR.setVisibility(View.GONE);

                        logitoCarnet.setVisibility(View.VISIBLE);
                        txtMensaje.setVisibility(View.VISIBLE);

                        logitoCarnet.setImageResource(R.drawable.icono_contenido_no_disponible);
                        txtMensaje.setText(getString(R.string.ErrorFragment));

                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                        construirAlerta.setIcon(R.drawable.icono_error);
                        construirAlerta.setMessage("Pero en este momento no es posible ver su carnet virtual debido a que:" + error.replace('"', ' ') + "\n\nPor favor, intentelo de nuevo.")
                                .setTitle("¡Lo sentimos!");

                        construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {}});

                        AlertDialog ejecutarMensaje = construirAlerta.create();
                        ejecutarMensaje.show();

                        /* Este sirve solo para el logcat:
                         * System.out.println(error); */
                    } catch (Exception error) {
                        /* El printStackTrace(), sirve para aspectos de depuración.
                         * Esto debido a que ayuda a entender donde y porque ocurrio -
                         * un error durante la ejecución del proyecto. En este caso -
                         * las excepciones respectivamente.
                         *
                         * error.printStackTrace(); */
                        fotoPerfil.setVisibility(View.GONE);
                        carnetQR.setVisibility(View.GONE);

                        logitoCarnet.setVisibility(View.VISIBLE);
                        txtMensaje.setVisibility(View.VISIBLE);

                        logitoCarnet.setImageResource(R.drawable.icono_contenido_no_disponible);
                        txtMensaje.setText(getString(R.string.ErrorFragment));

                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                        construirAlerta.setIcon(R.drawable.icono_error);
                        construirAlerta.setMessage("Pero no es posible visualizar su carnet virtual en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                                .setTitle("¡Lo sentimos!");

                        construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {}});

                        AlertDialog ejecutarMensaje = construirAlerta.create();
                        ejecutarMensaje.show();
                    }
                }
            }


            @Override
            public void onFailure(Call<String> call, Throwable t) {
                /* Sirve para ver en que fallo, el usuario(a) no lo debe ver:
                 * Toast.makeText(getActivity(), t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                fotoPerfil.setVisibility(View.GONE);
                carnetQR.setVisibility(View.GONE);

                logitoCarnet.setVisibility(View.VISIBLE);
                txtMensaje.setVisibility(View.VISIBLE);

                logitoCarnet.setImageResource(R.drawable.icono_contenido_no_disponible);
                txtMensaje.setText(getString(R.string.ErrorFragment));

                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero no es posible visualizar su carnet virtual en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }
        });
    }


    /* Metodo que sirve para validar los permisos del usuario(a) que ha iniciado sesión, esto para -
     * poder continuar con la navegación dentro de la aplicación móvil respectivamente. */
    private Integer ValidarPermisos(Boolean Leer) {
        if(Leer == false) {
            fotoPerfil.setVisibility(View.GONE);
            carnetQR.setVisibility(View.GONE);

            logitoCarnet.setVisibility(View.VISIBLE);
            txtMensaje.setVisibility(View.VISIBLE);

            logitoCarnet.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.AutorizacionDenegada));

            if(mensajeCarnetVirtual != true) {
                AlertDialog.Builder construirAlertaCrear = new AlertDialog.Builder(getActivity());
                construirAlertaCrear.setIcon(R.drawable.icono_error);
                construirAlertaCrear.setMessage("Pero no tienes la autorización necesaria para visualizar esta información.")
                        .setTitle("¡Lo sentimos!");

                construirAlertaCrear.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajeCarnetVirtual = true;
                    }
                });

                AlertDialog ejecutarMensajeCrear = construirAlertaCrear.create();
                ejecutarMensajeCrear.show();
            }

            return 0;
        }

        //El 5 se refiere a que el usuario(a) que inicio sesión si esta autorizado(a).
        return 5;
    }
}