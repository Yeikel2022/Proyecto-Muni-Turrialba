package com.proyectotcu.muniturrialba.index;

import android.Manifest;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.fragment.app.Fragment;

import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;

import com.proyectotcu.muniturrialba.R;
import com.proyectotcu.muniturrialba.manejoAPI.ConexionAPI;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.RegistroArchivoEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.RegistroArchivoInterface;
import com.proyectotcu.muniturrialba.moduloAdministracionArchivos.AdministracionArchivosActivity;
import com.proyectotcu.muniturrialba.moduloEmpleados.ControlEmpleadosActivity;
import com.proyectotcu.muniturrialba.moduloReporteria.ReporteriaActivity;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class MenuFragment extends Fragment {

    //Variables globales para esta clase.
    Button botonEmpleado, botonReporteria, botonAdministracionArchivos;
    TextView txtMensaje;
    ImageView logitoMenu;
    ScrollView scrollVerticalMenu;
    List<RegistroArchivoEntitie> datosOrdenados = new ArrayList<>();

    static Boolean mensajeMenuPrincipal = false;
    static Boolean mensajeNotificaciones = false;

    protected static Boolean menuPermitirTokenRefrescado = false;


    //Interfaz que contiene los métodos de la entidad archivo.
    RegistroArchivoInterface registroArchivoInterface;


    /* A diferencia de las actividades, al ser esto un fragmento, no se -
     * puede usar el ViewBinding para acceder a los recursos de una forma -
     * más sencilla, por lo que se hizo de la manera manual respectivamente. */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_menu, container, false);
        botonEmpleado = view.findViewById(R.id.btn_ControlEmpleado);
        botonReporteria = view.findViewById(R.id.btn_Reporteria);
        botonAdministracionArchivos = view.findViewById(R.id.btn_AdministracionArchivos);
        scrollVerticalMenu = view.findViewById(R.id.sv_ScrollVertical_Modulos);

        botonEmpleado.setVisibility(View.INVISIBLE);
        botonReporteria.setVisibility(View.INVISIBLE);
        botonAdministracionArchivos.setVisibility(View.INVISIBLE);

        logitoMenu = view.findViewById(R.id.img_fotoMenu);
        txtMensaje = view.findViewById(R.id.txt_MensajeMenu);

        logitoMenu.setVisibility(View.GONE);
        txtMensaje.setVisibility(View.GONE);

        try {
            /* Aqui lo que se esta haciendo es obtener tanto el token de acceso como del token refrescado, -
             * esto porque se va a necesitar más adelante. Asimismo, el token de acceso se utilizaria para -
             * obtener toda la información que trae del usuario(a), como son: el rol y los permisos de -
             * autorización respectivamente. */
            SharedPreferences archivoXML = getActivity().getSharedPreferences("Archivo_Autenticacion", Context.MODE_PRIVATE);
            String tokenAccesoGuardado = archivoXML.getString("JWT_tokenAcceso", null);
            String tokenRefrescadoGuardado = archivoXML.getString("JWT_tokenRefrescado", null);

            String[] partesToken = tokenAccesoGuardado.split("\\.");
            String cuerpoToken = new String(Base64.decode(partesToken[1], Base64.URL_SAFE), StandardCharsets.UTF_8);
            JSONObject json = new JSONObject(cuerpoToken);

            Integer campoRol = Integer.parseInt(json.optString("rol"));
            Boolean campoPermisoLeer = Boolean.parseBoolean(json.optString("permiso_Leer"));
            Boolean campoPermisoCrear = Boolean.parseBoolean(json.optString("permiso_Crear"));
            Boolean campoPermisoActualizar = Boolean.parseBoolean(json.optString("permiso_Actualizar"));
            Boolean campoPermisoEliminar = Boolean.parseBoolean(json.optString("permiso_Eliminar"));

            String campoNombre = json.optString("nombre");
            String campoPrimerApellido = json.optString("primer_Apellido");
            String campoSegundoApellido = json.optString("segundo_Apellido");
            String campoCorreo = json.optString("correo");


            /* Una vez hecho eso, lo que seguiria seria validar los permisos del usuario(a) que ha iniciado sesión. -
             * Y, si luego de eso, la respuesta que trae es un 5, entonces quiere decir que si esta autorizado(a) -
             * para acceder a los módulos correspondientes. */
            Integer respuestaPermisos = ValidarPermisos(campoPermisoLeer, campoPermisoCrear, campoPermisoActualizar, campoPermisoEliminar);
            if (respuestaPermisos == 5) {

                //Aqui se valida si el usuario(a) tiene el rol: "Moderador".
                if (campoRol == 1) {
                    botonEmpleado.setVisibility(View.VISIBLE);
                    botonReporteria.setVisibility(View.VISIBLE);
                    botonAdministracionArchivos.setVisibility(View.VISIBLE);

                    botonEmpleado.setOnClickListener(v -> VistaEmpleados());
                    botonReporteria.setOnClickListener(v -> VistaReporteria());
                    botonAdministracionArchivos.setOnClickListener(v -> VistaAdministracionArchivos());

                    NotificacionArchivo(tokenAccesoGuardado, tokenRefrescadoGuardado, campoNombre,
                            campoPrimerApellido, campoSegundoApellido, campoCorreo);
                }

                //Aqui se valida si el usuario(a) tiene el rol: "Administrador".
                if (campoRol == 2) {
                    botonEmpleado.setVisibility(View.VISIBLE);
                    botonReporteria.setVisibility(View.VISIBLE);
                    botonAdministracionArchivos.setVisibility(View.VISIBLE);

                    botonEmpleado.setOnClickListener(v -> VistaEmpleados());
                    botonReporteria.setOnClickListener(v -> VistaReporteria());
                    botonAdministracionArchivos.setOnClickListener(v -> VistaAdministracionArchivos());

                    NotificacionArchivo(tokenAccesoGuardado, tokenRefrescadoGuardado, campoNombre,
                            campoPrimerApellido, campoSegundoApellido, campoCorreo);
                }

                //Aqui se valida si el usuario(a) tiene el rol: "Empleado".
                if (campoRol == 3) {
                    botonEmpleado.setVisibility(View.VISIBLE);
                    botonReporteria.setVisibility(View.GONE);
                    botonAdministracionArchivos.setVisibility(View.VISIBLE);

                    botonEmpleado.setOnClickListener(v -> VistaEmpleados());
                    botonAdministracionArchivos.setOnClickListener(v -> VistaAdministracionArchivos());

                    NotificacionArchivo(tokenAccesoGuardado, tokenRefrescadoGuardado, campoNombre,
                            campoPrimerApellido, campoSegundoApellido, campoCorreo);
                }
            }

        } catch (Exception error) {
            botonEmpleado.setVisibility(View.GONE);
            botonReporteria.setVisibility(View.GONE);
            botonAdministracionArchivos.setVisibility(View.GONE);
            scrollVerticalMenu.setVisibility(View.GONE);

            logitoMenu.setVisibility(View.VISIBLE);
            txtMensaje.setVisibility(View.VISIBLE);

            logitoMenu.setImageResource(R.drawable.icono_contenido_no_disponible);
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
    private Integer ValidarPermisos(Boolean Leer, Boolean Crear, Boolean Actualizar, Boolean Eliminar) {

        if(Leer == false && Crear == false && Actualizar == false && Eliminar == false) {
            botonEmpleado.setVisibility(View.GONE);
            botonReporteria.setVisibility(View.GONE);
            botonAdministracionArchivos.setVisibility(View.GONE);
            scrollVerticalMenu.setVisibility(View.GONE);

            logitoMenu.setVisibility(View.VISIBLE);
            txtMensaje.setVisibility(View.VISIBLE);

            logitoMenu.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.AutorizacionDenegada));

            if(mensajeMenuPrincipal != true) {
                AlertDialog.Builder construirAlertaAutorizacion = new AlertDialog.Builder(getActivity());
                construirAlertaAutorizacion.setIcon(R.drawable.icono_error);
                construirAlertaAutorizacion.setMessage("Pero no tienes la autorización necesaria para visualizar estos apartados en el menú principal.")
                        .setTitle("¡Lo sentimos!");

                construirAlertaAutorizacion.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajeMenuPrincipal = true;
                    }});

                AlertDialog ejecutarMensajeAutorizacion = construirAlertaAutorizacion.create();
                ejecutarMensajeAutorizacion.show();
            }

            return 0;
        }


        if(Leer == false) {
            botonEmpleado.setVisibility(View.GONE);
            botonReporteria.setVisibility(View.GONE);
            botonAdministracionArchivos.setVisibility(View.GONE);
            scrollVerticalMenu.setVisibility(View.GONE);

            logitoMenu.setVisibility(View.VISIBLE);
            txtMensaje.setVisibility(View.VISIBLE);

            logitoMenu.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.AutorizacionDenegada));

            if(mensajeMenuPrincipal != true) {
                AlertDialog.Builder construirAlertaAutorizacion = new AlertDialog.Builder(getActivity());
                construirAlertaAutorizacion.setIcon(R.drawable.icono_error);
                construirAlertaAutorizacion.setMessage("Pero no tienes la autorización necesaria para visualizar estos apartados en el menú principal.")
                        .setTitle("¡Lo sentimos!");

                construirAlertaAutorizacion.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajeMenuPrincipal = true;
                    }});

                AlertDialog ejecutarMensajeAutorizacion = construirAlertaAutorizacion.create();
                ejecutarMensajeAutorizacion.show();
            }

            return 0;
        }

        //El 5 se refiere a que el usuario(a) que inicio sesión si esta autorizado(a).
        return 5;
    }


    /* Metodo que sirve para llevar el usuario(a) hacia la vista de control de empleados -
     * respectivamente. */
    private void VistaEmpleados() {
        Intent intentEmpleado = new Intent(getActivity(), ControlEmpleadosActivity.class);

        startActivity(intentEmpleado);

        getActivity().finish();
    }


    /* Metodo que sirve para llevar el usuario(a) hacia la vista de reporteria -
     * respectivamente. */
    private void VistaReporteria() {
        Intent intentReporteria = new Intent(getActivity(), ReporteriaActivity.class);

        startActivity(intentReporteria);

        getActivity().finish();
    }


    /* Metodo que sirve para llevar el usuario(a) hacia la vista de administración -
     * de archivos respectivamente. */
    private void VistaAdministracionArchivos() {
        Intent intentArchivos = new Intent(getActivity(), AdministracionArchivosActivity.class);

        startActivity(intentArchivos);

        getActivity().finish();
    }


    /* Metodo que sirve para notificar al usuario(a) si recibio un registro de -
     * archivo que le fue compartido. */
    public void NotificacionArchivo(String tokenAcceso, String tokenRefrescado, String nombre,
                                    String primerApellido, String segundoApellido, String correo) {
        try {
            /* Aqui lo que se valida es si el usuario(a) puede usar o no el token refrescado, de -
             * forma que asi se pueda tener un buen manejo en cuanto al uso de los tokens, ya que -
             * como tal el que se debe de usar en primera instancia es el token de acceso. */
            if(menuPermitirTokenRefrescado == false) {
                registroArchivoInterface = ConexionAPI.Conexion_API_Archivo(getActivity(), false);

            } else {
                registroArchivoInterface = ConexionAPI.Conexion_API_Archivo(getActivity(), true);
            }

            /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para obtener los archivos compartidos -
             * desde el API. */
            Call<List<RegistroArchivoEntitie>> obtenerArchivosCompartidos = registroArchivoInterface.
                    obtenerArchivosCompartidos(correo, tokenAcceso, tokenRefrescado);

            obtenerArchivosCompartidos.enqueue(new Callback<List<RegistroArchivoEntitie>>() {
                @Override
                public void onResponse(Call<List<RegistroArchivoEntitie>> call, Response<List<RegistroArchivoEntitie>> response) {
                    if (response.isSuccessful()) {
                        try {
                            //Se inicializa la variable:
                            ArrayList<String> listaMensaje = new ArrayList<String>();

                            /* Aqui lo que se hace es ordenar los datos recibidos por medio -
                             * de la fecha de subida. */
                            datosOrdenados = response.body();
                            datosOrdenados.sort(new Comparator<RegistroArchivoEntitie>() {
                                @Override
                                public int compare(RegistroArchivoEntitie o1, RegistroArchivoEntitie o2) {
                                    return o1.getFechaSubida().compareToIgnoreCase(o2.getFechaSubida());
                                }
                            });

                            /* Aqui se recorre toda esa lista para saber cual tiene el estado compartido, -
                             * de modo que se pueda guardar en la variable: listaMensaje, y así mostrarlo -
                             * dentro de las notificaciones. Además de colocar el estado de ese archivo(s) -
                             * como recibido respectivamente. */
                            for(int i = 0; i < datosOrdenados.size(); i++) {
                                RegistroArchivoEntitie registroArchivo = datosOrdenados.get(i);
                                String fechaSubida = registroArchivo.getFechaSubida().trim();
                                String estadoArchivo = registroArchivo.getEstadoArchivo().trim();

                                if("Compartido".equals(estadoArchivo)) {
                                    listaMensaje.add("- " + registroArchivo.getNombreArchivo() + "." + registroArchivo.getFormatoArchivo().toLowerCase() + ". \n\n");

                                    Call<Boolean> confirmarArchivo = registroArchivoInterface.actualizarEstadoRegistroArchivo(
                                            "Recibido", fechaSubida, correo, tokenAcceso, tokenRefrescado);

                                    confirmarArchivo.enqueue(new Callback<Boolean>() {
                                        @Override
                                        public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                                            if (response.isSuccessful()) {
                                            } else {
                                                try {
                                                    /* Esto permite leer el error del Body, de modo -
                                                     * que sirva en el debug. */
                                                    String error = response.errorBody().string();
                                                    int errorRaw = response.raw().code();

                                                    if (errorRaw == 401) {
                                                        error = " Se finalizo la sesión de su cuenta.";
                                                    }

                                                    if(errorRaw == 404) {
                                                        error = " No se pudo actualizar el registro del archivo.";
                                                    }
                                                } catch (Exception error) {}
                                            }
                                        }

                                        @Override
                                        public void onFailure(Call<Boolean> call, Throwable t) {}
                                    });
                                }
                            }


                            /* Aqui lo que se esta haciendo es validar si la lista que esta enfocada -
                             * para mostrar un mensaje es distinto a cero, si resulta que si, entonces -
                             * se realizaria el proceso correspondiente para mostrarlo dentro de una -
                             * notificación. */
                            if(listaMensaje.size() != 0) {
                                String mensajeProveniente = "";

                                for(int j = 0; j < listaMensaje.size(); j++) {
                                    mensajeProveniente += listaMensaje.get(j);
                                }

                                /* Aqui lo que se esta haciendo es validar si el usuario(a) tiene activado el permiso -
                                 * de las notificaciones. */
                                if(ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.POST_NOTIFICATIONS)
                                        == PackageManager.PERMISSION_GRANTED) {

                                    /* Aqui lo que se esta haciendo es crear un hipervinculo para que se pueda usar -
                                     * dentro de la notificación. */
                                    Intent intentArchivosCompartidos = new Intent(getActivity(), AdministracionArchivosActivity.class);
                                    intentArchivosCompartidos.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    intentArchivosCompartidos.putExtra("Seccion_A_Mostrar", "Archivos_Compartidos");

                                    PendingIntent permisoNotificacion = PendingIntent.getActivity(getActivity(), 0,
                                            intentArchivosCompartidos, PendingIntent.FLAG_IMMUTABLE);


                                    /* Aqui lo que hace es instanciar un nuevo constructor para las notificaciones.
                                     * Esto es necesario porque con el nos permitira diseñar la notificación como -
                                     * son el icono, el titulo, la descripción, el tipo de prioridad, el intent y -
                                     * el cierre del mismo.
                                     *
                                     * NOTA: Como tal, en base a la documentación oficial, dice que nosotros podemos -
                                     * definir que tan intrusivo puede ser la notificación, ya que en versiones diferentes -
                                     * de Android esto suele tener un rol distinto, pero en escencia es importante definirlo. -
                                     * En este caso, como solo se quiere avisar sobre si le compartieron un archivo, entonces -
                                     * se deja con una prioridad normal.
                                     *
                                     * También, otro aspecto a mencionar es que en este constructor es necesario pasar -
                                     * el canal de notificaciones, esto para que pueda saber en que canal debe usar para -
                                     * mostrar la información respectivamente. */
                                    Bitmap mapearIcono = BitmapFactory.decodeResource(getResources(), R.drawable.turri15);
                                    NotificationCompat.Builder constructor = new NotificationCompat.Builder(getActivity(), "Canal_RecepcionArchivo")
                                            .setSmallIcon(R.drawable.icono_notificacion)
                                            .setLargeIcon(mapearIcono)
                                            .setContentTitle("¡Hola " + nombre + " " + primerApellido + " " + segundoApellido + "!")
                                            .setStyle(new NotificationCompat.BigTextStyle()
                                                    .bigText("Te compartieron un documento (o varios documentos) llamado: \n\n" + mensajeProveniente))
                                            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                                            .setContentIntent(permisoNotificacion)
                                            .setAutoCancel(true);

                                    /* Aqui lo que se esta haciendo es crear un manejador compacto de notificacion, esto para -
                                     * poder colocar el contructor que se creo para la notificación. Y una vez creada, se -
                                     * mostraria al usuario(a). */
                                    NotificationManagerCompat manejadorNotificacion = NotificationManagerCompat.from(getActivity());
                                    manejadorNotificacion.notify(1, constructor.build());

                                } else {
                                    AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                                    construirAlerta.setIcon(R.drawable.icono_advertencia);
                                    construirAlerta.setMessage("Pero no es posible visualizar la notificación en estos momentos debido a la falta de permisos. Por favor, acepte los permisos respectivos para mostrar la información.")
                                            .setTitle("¡Lo sentimos!");

                                    construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {}});

                                    AlertDialog ejecutarMensaje = construirAlerta.create();
                                    ejecutarMensaje.show();
                                }
                            }

                        } catch (Exception error) {
                            if(mensajeNotificaciones != true) {
                                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                                construirAlerta.setIcon(R.drawable.icono_error);
                                construirAlerta.setMessage("Pero no es posible visualizar la notificación en estos momentos debido a un problema técnico. Por favor, intentelo más tarde.\n" + "\nSi el problema persiste, entonces contactese con el personal técnico.")
                                        .setTitle("¡Lo sentimos!");

                                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        mensajeNotificaciones = true;
                                    }});

                                AlertDialog ejecutarMensaje = construirAlerta.create();
                                ejecutarMensaje.show();
                            }
                        }

                    } else {
                        try {
                            /* Esto permite leer el error del Body, de modo -
                             * que sirva en el debug. */
                            String error = response.errorBody().string();
                            int errorRaw = response.raw().code();

                            if(errorRaw == 401) {
                                menuPermitirTokenRefrescado = true;
                                error = " Se finalizo la sesión de su cuenta.";
                            }

                            if(errorRaw == 404) {
                                error = " No se pudieron obtener los registros de los archivos.";
                            }

                            /* Este sirve solo para el logcat:
                             * System.out.println(error); */
                        } catch (Exception error) {
                            /* El printStackTrace(), sirve para aspectos de depuración.
                             * Esto debido a que ayuda a entender donde y porque ocurrio -
                             * un error durante la ejecución del proyecto. En este caso -
                             * las excepciones respectivamente.
                             *
                             * error.printStackTrace(); */
                        }
                    }
                }


                @Override
                public void onFailure(Call<List<RegistroArchivoEntitie>> call, Throwable t) {
                    /* Sirve para ver en que fallo, el usuario(a) no lo debe ver:
                     * Toast.makeText(getActivity(), t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                }
            });

        } catch (Exception error) {
            if(mensajeNotificaciones != true) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero no es posible visualizar la notificación en estos momentos debido a un problema técnico. Por favor, intentelo más tarde.\n" + "\nSi el problema persiste, entonces contactese con el personal técnico.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajeNotificaciones = true;
                    }});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }
        }
    }
}