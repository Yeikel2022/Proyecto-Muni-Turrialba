package com.proyectotcu.muniturrialba.index;

import android.app.AlertDialog;
import android.app.NotificationManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts.*;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.provider.Settings;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.proyectotcu.muniturrialba.MainActivity;
import com.proyectotcu.muniturrialba.R;
import com.proyectotcu.muniturrialba.manejoAPI.ConexionAPI;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.UsuarioEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.UsuarioInterface;
import com.proyectotcu.muniturrialba.moduloAdministracionArchivos.AdministracionArchivosActivity;
import com.proyectotcu.muniturrialba.moduloAdministracionArchivos.ArchivoCompartidoFragment;
import com.proyectotcu.muniturrialba.moduloAdministracionArchivos.ArchivoRecienteActualizarActivity;
import com.proyectotcu.muniturrialba.moduloAdministracionArchivos.ArchivoRecienteCrearActivity;
import com.proyectotcu.muniturrialba.moduloAdministracionArchivos.ArchivoRecienteFragment;
import com.proyectotcu.muniturrialba.moduloAdministracionArchivos.HistorialArchivoFragment;
import com.proyectotcu.muniturrialba.moduloEmpleados.ControlEmpleadosActivity;
import com.proyectotcu.muniturrialba.moduloEmpleados.ControlSalarioFragment;
import com.proyectotcu.muniturrialba.moduloEmpleados.EmpleadoFragment;
import com.proyectotcu.muniturrialba.moduloEmpleados.PermisoTiempoFragment;
import com.proyectotcu.muniturrialba.moduloEmpleados.UsuarioEmpleadoActivity;
import com.proyectotcu.muniturrialba.moduloReporteria.ReportePermisoTiempoFragment;
import com.proyectotcu.muniturrialba.moduloReporteria.ReporteSalarioFragment;
import com.proyectotcu.muniturrialba.moduloReporteria.ReporteUsuarioFragment;
import com.proyectotcu.muniturrialba.moduloReporteria.ReporteriaActivity;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PerfilFragment extends Fragment {

    //Variables globales para esta clase.
    TextView txtMensaje, txtNombre, txtApellidos, txtCorreo;
    ImageView fotoPerfil, logitoPerfil;
    Button botonPermisos, botonCerrar;

    ImageButton botonEditarPerfil;
    ScrollView scrollVerticalPerfil;
    ActivityResultLauncher<PickVisualMediaRequest> SelectorImagen;
    String imagenBase64;

    static Boolean mensajePerfil = false;
    protected static Boolean perfilPermitirTokenRefrescado = false;


    //Interfaz que contiene los métodos de la entidad usuario.
    UsuarioInterface usuarioInterface;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_perfil, container, false);
        fotoPerfil = view.findViewById(R.id.img_fotoPerfil);
        logitoPerfil = view.findViewById(R.id.img_errorFotoPerfil);

        botonEditarPerfil = view.findViewById(R.id.btn_editarPerfil);
        botonCerrar = view.findViewById(R.id.btn_CerrarSesion);
        botonPermisos = view.findViewById(R.id.btn_Permisos);
        scrollVerticalPerfil = view.findViewById(R.id.sv_ScrollVertical_Perfil);

        txtNombre = view.findViewById(R.id.txt_NombreUsuario);
        txtApellidos = view.findViewById(R.id.txt_ApellidosUsuario);
        txtCorreo = view.findViewById(R.id.txt_CorreoUsuario);
        txtMensaje = view.findViewById(R.id.txt_MensajePerfil);

        txtNombre.setVisibility(View.INVISIBLE);
        txtApellidos.setVisibility(View.INVISIBLE);
        txtCorreo.setVisibility(View.INVISIBLE);

        logitoPerfil.setVisibility(View.GONE);
        txtMensaje.setVisibility(View.GONE);

        fotoPerfil.setVisibility(View.INVISIBLE);
        botonEditarPerfil.setVisibility(View.INVISIBLE);
        botonCerrar.setVisibility(View.INVISIBLE);
        botonPermisos.setVisibility(View.INVISIBLE);

        try {
            /* Aqui lo que se esta haciendo es obtener tanto el token de acceso como del token refrescado, -
             * esto porque se va a necesitar más adelante. Asimismo, el token de acceso se utilizaria para -
             * obtener toda la información que trae del usuario(a), como son: el correo electrónico, el rol -
             * y los permisos de autorización respectivamente. */
            SharedPreferences archivoXML = getActivity().getSharedPreferences("Archivo_Autenticacion", Context.MODE_PRIVATE);
            String tokenAccesoGuardado = archivoXML.getString("JWT_tokenAcceso", null);
            String tokenRefrescadoGuardado = archivoXML.getString("JWT_tokenRefrescado", null);

            String[] partesToken = tokenAccesoGuardado.split("\\.");
            String cuerpoToken = new String(Base64.decode(partesToken[1], Base64.URL_SAFE), StandardCharsets.UTF_8);
            JSONObject json = new JSONObject(cuerpoToken);

            String campoCorreo = json.optString("correo");
            Integer campoRol = Integer.parseInt(json.optString("rol"));
            Boolean campoPermisoLeer = Boolean.parseBoolean(json.optString("permiso_Leer"));
            Boolean campoPermisoActualizar = Boolean.parseBoolean(json.optString("permiso_Actualizar"));


            /* Aqui lo que se esta haciendo es validar si el usuario(a) tiene el rol: "Moderador", -
             * "Administrador" o "Empleado". */
            if (campoRol == 1 || campoRol == 2 || campoRol == 3) {

                /* Una vez hecho eso, lo que seguiria seria validar los permisos del usuario(a) que -
                 * ha iniciado sesión. Y, si luego de eso, la respuesta que trae es un 5, entonces -
                 * quiere decir que si esta autorizado(a) para acceder a las opciones del perfil. */
                Integer respuestaPermisos = ValidarPermisosUsuario(campoPermisoLeer, campoPermisoActualizar);
                if (respuestaPermisos == 5) {
                    txtNombre.setVisibility(View.VISIBLE);
                    txtApellidos.setVisibility(View.VISIBLE);
                    txtCorreo.setVisibility(View.VISIBLE);

                    fotoPerfil.setVisibility(View.VISIBLE);
                    botonEditarPerfil.setVisibility(View.VISIBLE);
                    botonCerrar.setVisibility(View.VISIBLE);
                    botonPermisos.setVisibility(View.VISIBLE);

                    botonCerrar.setOnClickListener(v -> {
                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                        construirAlerta.setIcon(R.drawable.icono_cancelar);
                        construirAlerta.setMessage("¿Esta completamente seguro(a) de cerrar sesión?")
                                .setTitle("Cerrar Sesión.");

                        construirAlerta.setPositiveButton("Si.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                VistaCerrarSesion(tokenAccesoGuardado, tokenRefrescadoGuardado);
                            }
                        });

                        construirAlerta.setNegativeButton("No.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Toast.makeText(getActivity(), "¡No se cerro la sesión!", Toast.LENGTH_LONG).show();
                            }
                        });

                        AlertDialog ejecutarMensaje = construirAlerta.create();
                        ejecutarMensaje.show();
                    });

                    botonPermisos.setOnClickListener(v -> VistaPermisos());

                    /* NOTA: Aqui lo que se esta haciendo es usar una opción llamada: photo picker, -
                     * el cual es una forma más optimizada y nueva que ofrece Google para que el -
                     * usuario(a) pueda seleccionar una imagen en su galeria respectivamente.
                     *
                     * Además, esto asegura que solo pueda acceder a las imagenes (de ahi el porque se -
                     * puso: "PickVisualMedia.ImageOnly.INSTANCE"), lo que evita la solicitud de permisos -
                     * innecesarios. */
                    botonEditarPerfil.setOnClickListener(v -> SelectorImagen.launch(new PickVisualMediaRequest.
                            Builder().setMediaType(PickVisualMedia.ImageOnly.INSTANCE).build()));

                    /* Ahora, esto también se relaciona con el botonEditarPerfil debido a que cuando -
                     * se abre la galeria, este comando ayuda a registrar la acción que va a hacer el -
                     * usuario(a), lo cual, si es que pasa el escenario de que selecciono una imagen, -
                     * entonces se realizaria el proceso necesario para hacer el cambio de su foto perfil.
                     *
                     * NOTA: El uri es básicamente la ruta que indica donde esta la imagen seleccionada, -
                     * de modo que con ese dato, se podria acceder a ella sin muchos problemas. */
                    SelectorImagen = registerForActivityResult(new PickVisualMedia(), uri -> {
                        if (uri != null) {
                            /* Este comando seria para ver si se pudo seleccionar la imagen, lo que -
                             * sirve de mucho para cuestiones de depuración:
                             * Log.d("Imagen", "Si se pudo seleccionar la imagen, la cual es la siguiente: " + uri); */
                            CambiarFotoPerfil(campoCorreo, tokenAccesoGuardado, tokenRefrescadoGuardado, uri);
                        }
                    });

                    MostrarDatosPerfil(campoCorreo, tokenAccesoGuardado, tokenRefrescadoGuardado);
                }


                /* Si en la validación trae un 3, quiere decir que el usuario no esta autorizado(a) para hacer algún -
                 * cambio en la foto de perfil respectivamente. */
                if (respuestaPermisos == 3) {
                    txtNombre.setVisibility(View.VISIBLE);
                    txtApellidos.setVisibility(View.VISIBLE);
                    txtCorreo.setVisibility(View.VISIBLE);

                    fotoPerfil.setVisibility(View.VISIBLE);
                    botonCerrar.setVisibility(View.VISIBLE);
                    botonPermisos.setVisibility(View.VISIBLE);

                    botonCerrar.setOnClickListener(v -> {
                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                        construirAlerta.setIcon(R.drawable.icono_cancelar);
                        construirAlerta.setMessage("¿Esta completamente seguro(a) de cerrar sesión?")
                                .setTitle("Cerrar Sesión.");

                        construirAlerta.setPositiveButton("Si.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                VistaCerrarSesion(tokenAccesoGuardado, tokenRefrescadoGuardado);
                            }
                        });

                        construirAlerta.setNegativeButton("No.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Toast.makeText(getActivity(), "¡No se cerro la sesión!", Toast.LENGTH_LONG).show();
                            }
                        });

                        AlertDialog ejecutarMensaje = construirAlerta.create();
                        ejecutarMensaje.show();
                    });

                    botonPermisos.setOnClickListener(v -> VistaPermisos());

                    MostrarDatosPerfil(campoCorreo, tokenAccesoGuardado, tokenRefrescadoGuardado);
                }


                /* Si en la validación trae un 1, quiere decir que ese usuario no esta autorizado(a) -
                 * para acceder a los permisos de la aplicación móvil respectivamente. */
                if (respuestaPermisos == 1) {
                    txtNombre.setVisibility(View.VISIBLE);
                    txtApellidos.setVisibility(View.VISIBLE);
                    txtCorreo.setVisibility(View.VISIBLE);

                    fotoPerfil.setVisibility(View.VISIBLE);
                    botonEditarPerfil.setVisibility(View.VISIBLE);
                    botonCerrar.setVisibility(View.VISIBLE);

                    botonCerrar.setOnClickListener(v -> {
                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                        construirAlerta.setIcon(R.drawable.icono_cancelar);
                        construirAlerta.setMessage("¿Esta completamente seguro(a) de cerrar sesión?")
                                .setTitle("Cerrar Sesión.");

                        construirAlerta.setPositiveButton("Si.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                VistaCerrarSesion(tokenAccesoGuardado, tokenRefrescadoGuardado);
                            }
                        });

                        construirAlerta.setNegativeButton("No.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Toast.makeText(getActivity(), "¡No se cerro la sesión!", Toast.LENGTH_LONG).show();
                            }
                        });

                        AlertDialog ejecutarMensaje = construirAlerta.create();
                        ejecutarMensaje.show();
                    });

                    botonEditarPerfil.setOnClickListener(v -> SelectorImagen.launch(new PickVisualMediaRequest.
                            Builder().setMediaType(PickVisualMedia.ImageOnly.INSTANCE).build()));

                    SelectorImagen = registerForActivityResult(new PickVisualMedia(), uri -> {
                        if (uri != null) {
                            CambiarFotoPerfil(campoCorreo, tokenAccesoGuardado, tokenRefrescadoGuardado, uri);
                        }
                    });

                    MostrarDatosPerfil(campoCorreo, tokenAccesoGuardado, tokenRefrescadoGuardado);
                }


                /* Si en la validación trae un 0, quiere decir que ese usuario no esta autorizado(a) -
                 * para acceder a las opciones e información del perfil respectivamente. */
                if (respuestaPermisos == 0) {
                    botonCerrar.setOnClickListener(v -> {
                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                        construirAlerta.setIcon(R.drawable.icono_cancelar);
                        construirAlerta.setMessage("¿Esta completamente seguro(a) de cerrar sesión?")
                                .setTitle("Cerrar Sesión.");

                        construirAlerta.setPositiveButton("Si.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                VistaCerrarSesion(tokenAccesoGuardado, tokenRefrescadoGuardado);
                            }
                        });

                        construirAlerta.setNegativeButton("No.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Toast.makeText(getActivity(), "¡No se cerro la sesión!", Toast.LENGTH_LONG).show();
                            }
                        });

                        AlertDialog ejecutarMensaje = construirAlerta.create();
                        ejecutarMensaje.show();
                    });
                }
            }
        } catch (Exception error) {
            txtNombre.setVisibility(View.GONE);
            txtApellidos.setVisibility(View.GONE);
            txtCorreo.setVisibility(View.GONE);

            /* NOTA: Esto es por si da un nulo el botonEditarPerfil, ya que es el -
             * que va a ejecutar lo de la selección de imagen. Sin esto, puede -
             * suceder que la aplicación móvil se cierre abruptamente. */
            Boolean validacion = botonEditarPerfil == null;
            if (validacion != true) {
                botonEditarPerfil.setVisibility(View.GONE);
            }

            fotoPerfil.setVisibility(View.GONE);
            botonCerrar.setVisibility(View.VISIBLE);
            botonPermisos.setVisibility(View.GONE);

            logitoPerfil.setVisibility(View.VISIBLE);
            txtMensaje.setVisibility(View.VISIBLE);

            logitoPerfil.setImageResource(R.drawable.icono_contenido_no_disponible);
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

        return view;
    }


    /* Metodo que sirve para validar los permisos del usuario(a) que ha iniciado sesión, esto para -
     * poder continuar con la navegación dentro de la aplicación móvil respectivamente. */
    private Integer ValidarPermisosUsuario(Boolean Leer, Boolean Actualizar) {

        if(Leer == false && Actualizar == false) {
            botonEditarPerfil.setVisibility(View.GONE);
            fotoPerfil.setVisibility(View.GONE);

            txtNombre.setVisibility(View.GONE);
            txtApellidos.setVisibility(View.GONE);
            txtCorreo.setVisibility(View.GONE);

            botonCerrar.setVisibility(View.VISIBLE);
            botonPermisos.setVisibility(View.GONE);

            logitoPerfil.setVisibility(View.VISIBLE);
            txtMensaje.setVisibility(View.VISIBLE);

            logitoPerfil.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.AutorizacionDenegada));

            if(mensajePerfil != true) {
                AlertDialog.Builder construirAlertaCrear = new AlertDialog.Builder(getActivity());
                construirAlertaCrear.setIcon(R.drawable.icono_error);
                construirAlertaCrear.setMessage("Pero no tienes la autorización necesaria para visualizar la información de la cuenta.")
                        .setTitle("¡Lo sentimos!");

                construirAlertaCrear.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajePerfil = true;
                    }});

                AlertDialog ejecutarMensajeCrear = construirAlertaCrear.create();
                ejecutarMensajeCrear.show();
            }

            return 0;
        }


        if(Leer == false) {
            botonPermisos.setVisibility(View.GONE);

            if(mensajePerfil != true) {
                AlertDialog.Builder construirAlertaCrear = new AlertDialog.Builder(getActivity());
                construirAlertaCrear.setIcon(R.drawable.icono_error);
                construirAlertaCrear.setMessage("Pero no tienes la autorización necesaria para visualizar los permisos de la aplicación respectivamente.")
                        .setTitle("¡Lo sentimos!");

                construirAlertaCrear.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajePerfil = true;
                    }
                });

                AlertDialog ejecutarMensajeCrear = construirAlertaCrear.create();
                ejecutarMensajeCrear.show();
            }

            return 1;
        }


        if(Actualizar == false) {
            botonEditarPerfil.setVisibility(View.GONE);

            if(mensajePerfil != true) {
                AlertDialog.Builder construirAlertaCrear = new AlertDialog.Builder(getActivity());
                construirAlertaCrear.setIcon(R.drawable.icono_error);
                construirAlertaCrear.setMessage("Pero no tienes la autorización necesaria para actualizar la información de la cuenta.")
                        .setTitle("¡Lo sentimos!");

                construirAlertaCrear.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajePerfil = true;
                    }
                });

                AlertDialog ejecutarMensajeCrear = construirAlertaCrear.create();
                ejecutarMensajeCrear.show();
            }

            return 3;
        }

        //El 5 se refiere a que el usuario(a) que inicio sesión si esta autorizado(a).
        return 5;
    }


    /* Metodo que sirve para mostrar los datos del usuario(a), esto dentro de la aplicación -
     * móvil respectivamente. */
    private void MostrarDatosPerfil(String correoUsuario, String tokenAcceso, String tokenRefrescado) {
        /* Aqui lo que se valida es si el usuario(a) puede usar o no el token refrescado, de -
         * forma que asi se pueda tener un buen manejo en cuanto al uso de los tokens, ya que -
         * como tal el que se debe de usar en primera instancia es el token de acceso. */
        if(perfilPermitirTokenRefrescado == false) {
            usuarioInterface = ConexionAPI.Conexion_API(getActivity(), false);

        } else {
            usuarioInterface = ConexionAPI.Conexion_API(getActivity(), true);
        }

        /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para obtener la información -
         * del usuario(a) desde el API. */
        Call<UsuarioEntitie> usuario = usuarioInterface.obtenerUsuario(correoUsuario, tokenAcceso, tokenRefrescado);

        usuario.enqueue(new Callback<UsuarioEntitie>() {
            @Override
            public void onResponse(Call<UsuarioEntitie> call, Response<UsuarioEntitie> response) {
                if (response.isSuccessful()) {
                    /* Aqui lo que se está haciendo es colocar el nombre, los apellidos y el correo -
                     * electrónico del usuario(a) en la pantalla del perfil respectivamente. */
                    String Nombre = response.body().getNombre().toString().trim();
                    String Apellidos = response.body().getApellido_1().toString().trim() + " " + response.body().getApellido_2().toString().trim();
                    String Correo = response.body().getCorreo_Electronico().toString().trim();

                    txtNombre.setText(Nombre);
                    txtApellidos.setText(Apellidos);
                    txtCorreo.setText(Correo);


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
                            perfilPermitirTokenRefrescado = true;
                            error = " Se finalizo la sesión de su cuenta.";
                        }

                        if(errorRaw == 404) {
                            error = " No se pudo obtener el usuario(a).";
                        }

                        txtNombre.setVisibility(View.GONE);
                        txtApellidos.setVisibility(View.GONE);
                        txtCorreo.setVisibility(View.GONE);

                        Boolean validacion = botonEditarPerfil == null;
                        if (validacion != true) {
                            botonEditarPerfil.setVisibility(View.GONE);
                        }

                        fotoPerfil.setVisibility(View.GONE);
                        botonCerrar.setVisibility(View.VISIBLE);
                        botonPermisos.setVisibility(View.GONE);

                        logitoPerfil.setVisibility(View.VISIBLE);
                        txtMensaje.setVisibility(View.VISIBLE);

                        logitoPerfil.setImageResource(R.drawable.icono_contenido_no_disponible);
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
                        txtNombre.setVisibility(View.GONE);
                        txtApellidos.setVisibility(View.GONE);
                        txtCorreo.setVisibility(View.GONE);

                        Boolean validacion = botonEditarPerfil == null;
                        if (validacion != true) {
                            botonEditarPerfil.setVisibility(View.GONE);
                        }

                        fotoPerfil.setVisibility(View.GONE);
                        botonCerrar.setVisibility(View.VISIBLE);
                        botonPermisos.setVisibility(View.GONE);

                        logitoPerfil.setVisibility(View.VISIBLE);
                        txtMensaje.setVisibility(View.VISIBLE);

                        logitoPerfil.setImageResource(R.drawable.icono_contenido_no_disponible);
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
                txtNombre.setVisibility(View.GONE);
                txtApellidos.setVisibility(View.GONE);
                txtCorreo.setVisibility(View.GONE);

                Boolean validacion = botonEditarPerfil == null;
                if (validacion != true) {
                    botonEditarPerfil.setVisibility(View.GONE);
                }

                fotoPerfil.setVisibility(View.GONE);
                botonCerrar.setVisibility(View.VISIBLE);
                botonPermisos.setVisibility(View.GONE);

                logitoPerfil.setVisibility(View.VISIBLE);
                txtMensaje.setVisibility(View.VISIBLE);

                logitoPerfil.setImageResource(R.drawable.icono_contenido_no_disponible);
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
    }


    /* Metodo que sirve para cambiar la foto de perfil del usuario(a), dentro de -
     * la aplicación móvil respectivamente. */
    private void CambiarFotoPerfil(String correoUsuario, String tokenAcceso, String tokenRefrescado, Uri uri) {
        try {
            /* Lo primero que hay que hacer es crear un InputStream y un ByteArrayOutputStream, -
             * esto debido a que con el InputStream nos va a permitir leer los bytes, de ahí con -
             * ayuda del: "getContentResolver", nos va a permitir acceder al contenido del uri, -
             * el cual es la ruta de la imagen.
             *
             * Ahora, con el ByteArrayOutputStream lo que nos servira es guardar los datos de esa uri -
             * de una forma automatica (o dinamica), y luego de eso, se podria obtener dichos datos por -
             * medio de un arreglo de bytes. Básicamente, esto es una cajita que nos guardara esos datos. */
            InputStream lectorDatos = getActivity().getContentResolver().openInputStream(uri);
            ByteArrayOutputStream cajita = new ByteArrayOutputStream();

            /* Luego, lo segundo seria ahora obtener esos datos del uri por medio del while, -
             * el cual con ayuda de la variable: "lectorDatos", lo que haria es que desde la -
             * posición 0, se lean los datos del uri entre 16 KB, de modo que una vez leidos -
             * se guarde en la variable: datosLeidos. Y cuando ya no pueda leer más datos, se -
             * detenga, de ahi el porque se coloco que debe ser distinto de -1.
             *
             * Ahora, otro aspecto a mencionar es que durante el transcurso del ciclo, se -
             * estaria guardando los datos del uri dentro de la variable: cajita, esto por -
             * lo comentado anteriormente. Además de que esos datos se guardaran desde la -
             * primera posición, osea 0. */
            int datosLeidos;
            byte[] memoriaTemporal = new byte[16384];
            while((datosLeidos = lectorDatos.read(memoriaTemporal, 0, memoriaTemporal.length)) != -1) {
                cajita.write(memoriaTemporal, 0, datosLeidos);
            }

            /* Luego, lo tercero seria ahora obtener esos datos como un arreglo de bytes, esto -
             * por medio de la variable: cajita, ya que en la documentación del ByteArrayOutputStream, -
             * dicha clase contiene el comando: "toByteArray()", el cual nos permite obtener esos datos -
             * por medio de un arreglo (o lista) de tipo byte. Y una vez obtenido, se cierra la lectura -
             * del InputStream, por temas de buenas prácticas.
             *
             * Ahora, esto se hace porque en las imagenes se deben de manejar con un arreglo de bytes -
             * (osea byte[] en código) para poder manejar de mejor forma dicha imagen respectivamente. */
            byte[] datosImagen = cajita.toByteArray();
            lectorDatos.close();

            /* Después de eso, lo que se haria ahora es tomar la variable: "datosImagen", y codificarlos -
             * a una base de 64 caracteres, esto porque se evita que los datos binarios se corrompan -
             * durante la red. Asi que por eso se coloca este aspecto.
             *
             * Ahora, luego de eso, se emplea un RequestBody y un MultipartBody.part, esto debido a que -
             * con ayuda del RequestBody, nosotros podemos decirle que la variable: "imagenBase64", lo -
             * guarde como un texto plano, esto porque con el RequestBody podemos decirle cual es el -
             * contenido de la solicitud que vamos a enviar, que en este caso es la imagen.
             *
             * Ya con eso, con la ayuda del MultipartBody.part, nos permitira a decirle al endpoint (el cual -
             * fue el que se definio para enviar la imagen) que esto es parte del formulario, ya que en dicho -
             * endpoint se utiliza el Multipart que ofrece Retrofit.
             *
             * Por lo que se crea esa parte colocando dicho RequestBody, y agregandole también un nombre de campo -
             * que se llama: Imagen_Perfil. Básicamente, esto es similar a cuando se crea una nueva instancia de un -
             * SharedPreferences, por lo que fungiria como un identificador respectivamente. */
            imagenBase64 = Base64.encodeToString(datosImagen, Base64.DEFAULT);
            RequestBody archivoImagen = RequestBody.create(imagenBase64, MediaType.parse("text/plain"));
            MultipartBody.Part fotoPerfil = MultipartBody.Part.createFormData("Imagen_Perfil",null, archivoImagen);


            if(perfilPermitirTokenRefrescado == false) {
                usuarioInterface = ConexionAPI.Conexion_API(getActivity(), false);

            } else {
                usuarioInterface = ConexionAPI.Conexion_API(getActivity(), true);
            }

            /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para actualizar la foto -
             * de perfil del usuario(a) desde el API. */
            Call<Boolean> fotoUsuario = usuarioInterface.cambiarFotoPerfil(fotoPerfil, tokenAcceso, tokenRefrescado);

            fotoUsuario.enqueue(new Callback<Boolean>() {
                @Override
                public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(getActivity(), "¡La foto de perfil se cambio exitosamente!", Toast.LENGTH_LONG).show();

                        MostrarDatosPerfil(correoUsuario, tokenAcceso, tokenRefrescado);
                    } else {
                        try {
                            /* Esto permite leer el error del Body, de modo -
                             * que sirva en el debug. */
                            String error = response.errorBody().string();
                            int errorRaw = response.raw().code();

                            if(errorRaw == 401) {
                                perfilPermitirTokenRefrescado = true;
                                error = " Se finalizo la sesión de su cuenta.";
                            }

                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero en este momento no es posible actualizar la información debido a que:" + error.replace('"', ' ') + "\n\nPor favor, intentelo de nuevo.")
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
                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero no es posible actualizar la información en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                public void onFailure(Call<Boolean> call, Throwable t) {
                    /* Sirve para ver en que fallo, el usuario(a) no lo debe ver:
                     * Toast.makeText(getActivity(), t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                    AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                    construirAlerta.setIcon(R.drawable.icono_error);
                    construirAlerta.setMessage("Pero no es posible actualizar la información en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                            .setTitle("¡Lo sentimos!");

                    construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {}});

                    AlertDialog ejecutarMensaje = construirAlerta.create();
                    ejecutarMensaje.show();
                }
            });

        } catch (Exception error) {
            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible actualizar la información en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }


    /* Metodo que sirve para ver los permisos que la aplicación móvil le ha solicitado al usuario(a) -
     * para poder funcionar correctamente. */
    private void VistaPermisos() {
        try {
            /* Aqui lo que se esta haciendo es primero realizar un intent, el cual, se le esta indicando -
             * que lo lleve hacia los detalles de una aplicación dentro de los ajustes del sistema, esto -
             * básicamente funge como un hipervinculo por decirlo de una manera.
             *
             * Ahora, con el Uri, lo que se esta haciendo es indicar la ruta donde se encuentra la aplicación -
             * móvil, de modo que una vez hecho eso, simplemente se le coloca esa ruta al intentConfiguracionApp -
             * y se ejecuta para que se lleve a los detalles de la aplicación. De forma que así el usuario(a) pueda -
             * revisar todos los permisos que solicita la aplicación móvil respectivamente. */
            Intent intentConfiguracionApp = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            Uri rutaAplicacion = Uri.fromParts("package", getActivity().getPackageName(), null);

            intentConfiguracionApp.setData(rutaAplicacion);
            startActivity(intentConfiguracionApp);

        } catch (Exception error) {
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


    /* Metodo que sirve para que el usuario(a) pueda cerrar sesión en la aplicación -
     * móvil respectivamente. */
    private void VistaCerrarSesion(String tokenAcceso, String tokenRefrescado) {
        try {
            /* Esto es para resetear todas aquellas variables que se estan utilizando -
             * en los diferentes módulos de la aplicación móvil. Comenzando primero con -
             * el módulo administrativo: */
            MenuFragment.mensajeMenuPrincipal = false;
            MenuFragment.mensajeNotificaciones = false;
            MenuFragment.menuPermitirTokenRefrescado = false;

            mensajePerfil = false;

            CarnetVirtualFragment.mensajeCarnetVirtual = false;
            CarnetVirtualFragment.carnetPermitirTokenRefrescado = false;

            AyudaFragment.mensajePermisosAyuda = false;
            AyudaFragment.ayudaPermitirTokenRefrescado = false;

            //Control de Empleados:
            ControlEmpleadosActivity.mensajeControlEmpleados = false;
            UsuarioEmpleadoActivity.usuarioEmpleado_PermitirTokenRefrescado = false;

            EmpleadoFragment.mensajeEmpleados = false;
            EmpleadoFragment.empleadosPermitirTokenRefrescado = false;

            PermisoTiempoFragment.mensajePermisosTiempo = false;
            PermisoTiempoFragment.permisosTiempo_PermitirTokenRefrescado = false;

            ControlSalarioFragment.mensajeSalarios = false;
            ControlSalarioFragment.controlSalario_PermitirTokenRefrescado = false;

            //Reporteria:
            ReporteriaActivity.mensajeReporteria = false;
            ReporteUsuarioFragment.mensajeReportesUsuarios = false;
            ReporteUsuarioFragment.autorizacionMantenerReporte = false;
            ReporteUsuarioFragment.reporteUsuarios_PermitirTokenRefrescado = false;
            ReporteUsuarioFragment.documentosPDF.clear();
            ReporteUsuarioFragment.respaldoReporteUsuario.clear();
            ReporteUsuarioFragment.contadorNumeroReporte = 0;

            ReportePermisoTiempoFragment.mensajeReportesTiempo = false;
            ReportePermisoTiempoFragment.autorizacionMantenerReporteTiempo = false;
            ReportePermisoTiempoFragment.reporteTiempo_PermitirTokenRefrescado = false;
            ReportePermisoTiempoFragment.documentosPDFTiempo.clear();
            ReportePermisoTiempoFragment.respaldoReporteTiempo.clear();
            ReportePermisoTiempoFragment.contadorNumeroReporteTiempo = 0;

            ReporteSalarioFragment.mensajeReportesSalarios = false;
            ReporteSalarioFragment.autorizacionMantenerReporteSalarios = false;
            ReporteSalarioFragment.reporteSalarios_PermitirTokenRefrescado = false;
            ReporteSalarioFragment.documentosPDFSalarios.clear();
            ReporteSalarioFragment.respaldoReporteSalario.clear();
            ReporteSalarioFragment.contadorNumeroReporteSalarios = 0;

            //Administración de Archivos:
            AdministracionArchivosActivity.mensajeAdministracionArchivo = false;
            ArchivoRecienteFragment.mensajeArchivoReciente = false;
            ArchivoRecienteFragment.archivoPermitirTokenRefrescado = false;

            ArchivoRecienteCrearActivity.autorizacionArchivoCrear = false;
            ArchivoRecienteActualizarActivity.autorizacionArchivoActualizar = false;
            ArchivoRecienteActualizarActivity.segundaAutorizacion_ArchivoActualizar = false;

            HistorialArchivoFragment.mensajeHistorialArchivo = false;
            HistorialArchivoFragment.historialPermitirTokenRefrescado = false;

            ArchivoCompartidoFragment.mensajeArchivosCompartidos = false;
            ArchivoCompartidoFragment.archivoCompartido_PermitirTokenRefrescado = false;

            /* Esta validación sirve para distinguir entre si el usuario(a) tiene el token de acceso y -
             * el token refrescado, o si unicamente tiene el token de acceso. De forma que así se evite -
             * posibles errores (y confusiones) a la hora de cerrar sesión y limpiar el archivo XML que -
             * contiene los tokens respectivamente. */
            if(tokenAcceso != null && tokenRefrescado != null) {
                if(perfilPermitirTokenRefrescado == false) {
                    usuarioInterface = ConexionAPI.Conexion_API(getActivity(), false);

                } else {
                    usuarioInterface = ConexionAPI.Conexion_API(getActivity(), true);
                }

                /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para actualizar el token -
                 * que contiene el usuario(a) desde el API antes de cerrar sesión. */
                Call<Boolean> actualizarToken = usuarioInterface.actualizarTokenUsuario(tokenAcceso, tokenRefrescado);

                actualizarToken.enqueue(new Callback<Boolean>() {
                    @Override
                    public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                        if (response.isSuccessful()) {
                            /* Aqui lo que se esta haciendo es eliminar absolutamente todos los datos que -
                             * ha guardado el archivo XML, que en este caso son los tokens del usuario(a), -
                             * como también de resetear las variables responsables de mantener la sesión y -
                             * de evitar que aparecia la pantalla del MainActivity, de forma que así se -
                             * mantenga siempre limpio respectivamente. */
                            SharedPreferences archivoXML = getContext().getSharedPreferences("Archivo_Autenticacion", Context.MODE_PRIVATE);
                            archivoXML.edit().clear().apply();

                            MainActivity.botonActivado = false;
                            MainActivity.botonMantenerSesion = false;
                            perfilPermitirTokenRefrescado = false;

                            //Esto sirve para eliminar el canal de notificaciones cuando el usuario(a) cierra sesión:
                            NotificationManager manejadorNotificaciones = ContextCompat.getSystemService(getActivity(), NotificationManager.class);

                            if(manejadorNotificaciones != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                manejadorNotificaciones.deleteNotificationChannel("Canal_RecepcionArchivo");
                            }

                            Intent intentPrincipal = new Intent(getActivity(), MainActivity.class);
                            startActivity(intentPrincipal);

                            /* NOTA: El finishAffinity, lo que permite es eliminar todas las pantallas -
                             * que puedan estar activas dentro de la aplicación móvil. De forma que asi -
                             * se mantenga la uniformidad y no afecte a la experiencia del usuario(a). */
                            getActivity().finishAffinity();

                        } else {
                            try {
                                /* Esto permite leer el error del Body, de modo -
                                 * que sirva en el debug. */
                                String error = response.errorBody().string();
                                int errorRaw = response.raw().code();

                                if(errorRaw == 401) {
                                    perfilPermitirTokenRefrescado = true;
                                }

                                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                                construirAlerta.setIcon(R.drawable.icono_error);
                                construirAlerta.setMessage("Pero no fue posible cerrar la sesión de su cuenta en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                                construirAlerta.setIcon(R.drawable.icono_error);
                                construirAlerta.setMessage("Pero no fue posible cerrar la sesión de su cuenta en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                    public void onFailure(Call<Boolean> call, Throwable t) {
                        /* Sirve para ver en que fallo, el usuario(a) no lo debe ver:
                         * Toast.makeText(getActivity(), t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                        construirAlerta.setIcon(R.drawable.icono_error);
                        construirAlerta.setMessage("Pero no fue posible cerrar la sesión de su cuenta en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                                .setTitle("¡Lo sentimos!");

                        construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {}});

                        AlertDialog ejecutarMensaje = construirAlerta.create();
                        ejecutarMensaje.show();
                    }
                });

            } else {
                SharedPreferences archivoXML = getContext().getSharedPreferences("Archivo_Autenticacion", Context.MODE_PRIVATE);
                archivoXML.edit().clear().apply();

                MainActivity.botonActivado = false;
                MainActivity.botonMantenerSesion = false;
                perfilPermitirTokenRefrescado = false;

                NotificationManager manejadorNotificaciones = ContextCompat.getSystemService(getActivity(), NotificationManager.class);

                if(manejadorNotificaciones != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    manejadorNotificaciones.deleteNotificationChannel("Canal_RecepcionArchivo");
                }

                Intent intentPrincipal = new Intent(getActivity(), MainActivity.class);
                startActivity(intentPrincipal);
                getActivity().finishAffinity();
            }
        } catch (Exception error) {
            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no fue posible cerrar la sesión de su cuenta en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico." + error)
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }
}