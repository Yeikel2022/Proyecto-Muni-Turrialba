package com.proyectotcu.muniturrialba.moduloReporteria;

import static android.view.View.GONE;
import static android.view.View.TEXT_ALIGNMENT_CENTER;
import static android.view.View.TEXT_ALIGNMENT_VIEW_START;
import static android.view.View.VISIBLE;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import android.util.Base64;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.SearchView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import com.proyectotcu.muniturrialba.R;
import com.proyectotcu.muniturrialba.manejoAPI.ConexionAPI;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.ExtensionPermisoTiempoEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.ExtensionReportePermisoTiempoEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.ReportePermisoTiempoEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.PermisoTiempoInterface;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ReportePermisoTiempoFragment extends Fragment {

    //Variables globales para esta clase.
    TextView txtNombre, txtApellidos, txtCedula, txtDepartamento, txtTipoPermiso, txtDescripcion, txtFechaAsignacion,
             txtFechaFinalizacion, campoNombre, campoApellidos, campoCedula, campoDepartamento, campoTipoPermiso,
             campoDescripcion, campoFechaAsignacion, campoFechaFinalizacion, campoNumeroReporte, campoReporteTiempo,
             txtMensaje;
    Integer LargoContenido, AnchoContenido, LargoCheckBox, AnchoCheckBox, LargoNumeroReporte, AnchoNumeroReporte,
            TamañoLetraContenido, margenContenido, margenCheckBox, margenTop, paddingTopContenido, paddingStartContenido,
            paddingStartCheckBox, paddingEndContenido;

    Button botonCrear, botonActualizar, botonEliminar, botonDescargar;
    TableRow tbrPrimeraFila, tbrPrimeraFilaReportesPDF, nuevaFila, filaGuardada;

    HorizontalScrollView scrollHorizontal, scrollHorizontalBotones, scrollHorizontalReportesPDF;
    TableRow.LayoutParams parametrosCheckBox, parametrosNumeroReporte, parametrosContenido;
    CheckBox botonSeleccion, campoCheckBox, campoCheckBoxReporte;
    TableLayout tblTablaReportesTiempo, tblTablaReportesPDF;

    ImageView logitoReportesTiempo;
    SearchView buscadorReportesTiempo;
    Uri documentoPDF;
    String idDocumento;

    List<ExtensionPermisoTiempoEntitie> datosOrdenados = new ArrayList<>();
    ArrayList<ExtensionPermisoTiempoEntitie> Lista_Tabla = new ArrayList<>();
    ArrayList<ExtensionPermisoTiempoEntitie> ListaDatos_DocumentoPDF = new ArrayList<>();

    public static ArrayList<ReportePermisoTiempoEntitie> documentosPDFTiempo = new ArrayList<>();
    public static ArrayList<ExtensionReportePermisoTiempoEntitie> respaldoReporteTiempo = new ArrayList<>();
    public static Boolean mensajeReportesTiempo = false;
    public static Boolean autorizacionMantenerReporteTiempo = false;
    public static Boolean reporteTiempo_PermitirTokenRefrescado = false;
    public static Integer contadorNumeroReporteTiempo = 0;


    //Interfaz que contiene los métodos de la entidad permiso de tiempo.
    PermisoTiempoInterface permisoTiempoInterface;


    /* A diferencia de las actividades, al ser esto un fragmento, no se -
     * puede usar el ViewBinding para acceder a los recursos de una forma -
     * más sencilla, por lo que se hizo de la manera manual respectivamente. */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_reporte_permisos_tiempo, container, false);
        logitoReportesTiempo = view.findViewById(R.id.img_fotoReportesTiempo);
        buscadorReportesTiempo = view.findViewById(R.id.sv_buscarReportesTiempo);

        botonCrear = view.findViewById(R.id.btn_GenerarReportesTiempo);
        botonActualizar = view.findViewById(R.id.btn_EditarReportesTiempo);
        botonEliminar = view.findViewById(R.id.btn_EliminarReportesTiempo);
        botonDescargar = view.findViewById(R.id.btn_DescargarReportesTiempo);
        botonSeleccion = view.findViewById(R.id.btn_SeleccionDatoReportes_Tiempo);

        txtNombre = view.findViewById(R.id.txt_NombreReportes_Tiempo);
        txtApellidos = view.findViewById(R.id.txt_ApellidosReportes_Tiempo);
        txtCedula = view.findViewById(R.id.txt_CedulaReportes_Tiempo);
        txtDepartamento = view.findViewById(R.id.txt_DepartamentoReportes_Tiempo);
        txtTipoPermiso = view.findViewById(R.id.txt_TipoPermisoReportes_Tiempo);
        txtDescripcion = view.findViewById(R.id.txt_DescripcionReportes_Tiempo);
        txtFechaAsignacion = view.findViewById(R.id.txt_FechaAsignacionReportes_Tiempo);
        txtFechaFinalizacion = view.findViewById(R.id.txt_FechaFinalizacionReportes_Tiempo);
        txtMensaje = view.findViewById(R.id.txt_MensajeReportesTiempo);

        scrollHorizontal = view.findViewById(R.id.hsv_ScrollHorizontalReportesTiempo);
        scrollHorizontalReportesPDF = view.findViewById(R.id.hsv_ScrollHorizontalReportesPDF_Tiempo);
        scrollHorizontalBotones = view.findViewById(R.id.hsv_ScrollHorizontalBotones_ReportesTiempo);

        tblTablaReportesTiempo = view.findViewById(R.id.tbl_TablaContenido_ReportesTiempo);
        tblTablaReportesPDF = view.findViewById(R.id.tbl_TablaReportesPDF_Tiempo);
        tbrPrimeraFila = view.findViewById(R.id.tbr_PrimeraFilaContenido_ReportesTiempo);
        tbrPrimeraFilaReportesPDF = view.findViewById(R.id.tbr_PrimeraFilaContenido_ReportesPDF_Tiempo);

        logitoReportesTiempo.setVisibility(GONE);
        txtMensaje.setVisibility(GONE);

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
            Boolean campoPermisoDescargar = Boolean.parseBoolean(json.optString("permiso_Descargar"));


            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                buscadorReportesTiempo.setTooltipText("Sirve para buscar el nombre de un empleado(a) que esta relacionado a un reporte de tiempo respectivamente. ");
            }

            buscadorReportesTiempo.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextChange(String newText) {
                    return false;
                }

                @Override
                public boolean onQueryTextSubmit(String query) {
                    BuscarPermisosTiempo(tokenAccesoGuardado, tokenRefrescadoGuardado, datosOrdenados, query);
                    buscadorReportesTiempo.clearFocus();
                    return true;
                }
            });

            buscadorReportesTiempo.setOnCloseListener(new SearchView.OnCloseListener() {
                @Override
                public boolean onClose() {
                    BuscarPermisosTiempo(tokenAccesoGuardado, tokenRefrescadoGuardado, datosOrdenados, "true");
                    buscadorReportesTiempo.clearFocus();
                    buscadorReportesTiempo.setIconifiedByDefault(true);
                    return false;
                }
            });


            /* Aqui lo que se esta haciendo es validar si el usuario(a) tiene el rol: "Moderador" o -
             * "Administrador". */
            if (campoRol == 1 || campoRol == 2) {
                Integer respuestaPermisos = ValidarPermisos(campoPermisoLeer, campoPermisoCrear, campoPermisoActualizar, campoPermisoEliminar, campoPermisoDescargar);

                if (respuestaPermisos == 5) {
                    botonCrear.setOnClickListener(v -> VistaGenerarReportesTiempo());
                    botonActualizar.setOnClickListener(v -> VistaEditarReportesTiempo());
                    botonEliminar.setOnClickListener(v -> {
                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                        construirAlerta.setIcon(R.drawable.icono_eliminar);
                        construirAlerta.setMessage("¿Esta completamente seguro(a) de eliminar este reporte de forma permanente?")
                                .setTitle("Eliminar Reporte de Tiempo.");

                        construirAlerta.setPositiveButton("Si.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                EliminarReportesTiempo();
                            }
                        });

                        construirAlerta.setNegativeButton("No.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Toast.makeText(getActivity(), "¡No se continuo con la eliminación!", Toast.LENGTH_LONG).show();
                            }
                        });

                        AlertDialog ejecutarMensaje = construirAlerta.create();
                        ejecutarMensaje.show();
                    });

                    botonDescargar.setOnClickListener(v -> {
                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                        construirAlerta.setIcon(R.drawable.icono_descargar);
                        construirAlerta.setMessage("¿Esta completamente seguro(a) de descargar este reporte de tiempo?")
                                .setTitle("Descargar Reporte de Tiempo.");

                        construirAlerta.setPositiveButton("Si.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                DescargarDocumentoPDF();
                            }
                        });

                        construirAlerta.setNegativeButton("No.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Toast.makeText(getActivity(), "¡No se continuo con la descarga del reporte!", Toast.LENGTH_LONG).show();
                            }
                        });

                        AlertDialog ejecutarMensaje = construirAlerta.create();
                        ejecutarMensaje.show();
                    });


                    /* Aqui lo que se hace es validar si en el argumento es distinto a nulo, y si lo es entonces obtendria el -
                     * documento PDF, la lista de datos que se utilizo y su identificador respectivamente.
                     *
                     * NOTA: Básicamente el: "getArguments()" es similar a cuando se esta utilizando un intent que lleva datos -
                     * gracias al: getStringExtra(), solo que este se usa en los fragmentos. */
                    if(getArguments() != null) {
                        documentoPDF = Uri.parse(getArguments().getString("DocumentoPDF_Tiempo"));
                        ListaDatos_DocumentoPDF = getArguments().getParcelableArrayList("ListaDatos_DocumentoPDF_TiempoGenerado");
                        idDocumento = getArguments().getString("idDocumentoTiempo");

                        /* Aqui lo que se esta haciendo es validar si el: "idDocumento" es igual a nulo, si lo es entonces quiere -
                         * decir que se esta creando un nuevo documento PDF, por lo que se colocaria ese documneto que genero y el -
                         * contador respectivamente. Pero, si resulta que no es nulo, entonces quiere decir que ese documento ya -
                         * habia sido creado previamente, lo que indicaria que se estaria actualizando ese documento. Por lo que -
                         * en ese caso se toma ese id existente y el documento PDF que se genero respectivamente. */
                        if(idDocumento == null) {
                            documentosPDFTiempo.add(new ReportePermisoTiempoEntitie(contadorNumeroReporteTiempo.toString(), documentoPDF.toString()));

                        } else {
                            documentosPDFTiempo.add(new ReportePermisoTiempoEntitie(idDocumento, documentoPDF.toString()));
                        }

                        /* Aqui lo que se esta haciendo es crear una lista en donde se respaldaria todos los documentos que fueron -
                         * generados (o modificados) junto con la lista de datos utilizada, de forma que se puedan utilizar en caso -
                         * que el usuario(a) desea actualizar algún documento PDF respectivamente. Además, también se autoriza la -
                         * opción para mostrar dichos reportes al usuario(a) dentro de la pantalla. */
                        respaldoReporteTiempo.add(new ExtensionReportePermisoTiempoEntitie(documentoPDF, ListaDatos_DocumentoPDF));
                        autorizacionMantenerReporteTiempo = true;
                    }


                    /* Aqui lo que se esta haciendo es mostrar la información sobre los reportes de tiempo y los documentos que fueron -
                     * generados o modificados respectivamente. */
                    MostrarPermisosTiempo(tokenAccesoGuardado, tokenRefrescadoGuardado, null, false);

                    if(autorizacionMantenerReporteTiempo != false) {
                        MostrarReportesTiempo();
                    }
                }
            }

        } catch (Exception error) {
            buscadorReportesTiempo.setVisibility(GONE);
            botonCrear.setVisibility(View.GONE);
            botonActualizar.setVisibility(View.GONE);
            botonEliminar.setVisibility(View.GONE);
            botonDescargar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontal.setVisibility(View.GONE);
            scrollHorizontalReportesPDF.setVisibility(View.GONE);

            logitoReportesTiempo.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoReportesTiempo.setImageResource(R.drawable.icono_contenido_no_disponible);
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
    private Integer ValidarPermisos(Boolean Leer, Boolean Crear, Boolean Actualizar, Boolean Eliminar, Boolean Descargar) {
        ArrayList<String> listaMensaje = new ArrayList<String>();
        String mensajeProveniente = "";

        if(Leer == false && Crear == false && Actualizar == false && Eliminar == false && Descargar == false) {
            buscadorReportesTiempo.setVisibility(GONE);
            botonCrear.setVisibility(View.GONE);
            botonActualizar.setVisibility(View.GONE);
            botonEliminar.setVisibility(View.GONE);
            botonDescargar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontal.setVisibility(View.GONE);
            scrollHorizontalReportesPDF.setVisibility(View.GONE);

            logitoReportesTiempo.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoReportesTiempo.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.AutorizacionDenegada));

            if(mensajeReportesTiempo != true) {
                AlertDialog.Builder construirAlertaAutorizacion = new AlertDialog.Builder(getActivity());
                construirAlertaAutorizacion.setIcon(R.drawable.icono_error);
                construirAlertaAutorizacion.setMessage("Pero no tienes la autorización necesaria para realizar alguna acción dentro de este apartado.")
                        .setTitle("¡Lo sentimos!");

                construirAlertaAutorizacion.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajeReportesTiempo = true;
                    }});

                AlertDialog ejecutarMensajeAutorizacion = construirAlertaAutorizacion.create();
                ejecutarMensajeAutorizacion.show();
            }

            return 0;
        }


        if(Leer == false) {
            buscadorReportesTiempo.setVisibility(GONE);
            botonCrear.setVisibility(View.GONE);
            botonActualizar.setVisibility(View.GONE);
            botonEliminar.setVisibility(View.GONE);
            botonDescargar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(GONE);
            scrollHorizontal.setVisibility(GONE);
            scrollHorizontalReportesPDF.setVisibility(GONE);

            logitoReportesTiempo.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoReportesTiempo.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.AutorizacionDenegada));

            listaMensaje.add("- Visualizar esta información.\n\n");
        }


        if(Crear == false) {
            botonCrear.setVisibility(GONE);
            listaMensaje.add("- Generar un nuevo reporte dentro de este apartado.\n\n");
        }


        if(Actualizar == false) {
            botonActualizar.setVisibility(GONE);
            listaMensaje.add("- Actualizar un reporte respectivamente.\n\n");
        }


        if(Eliminar == false) {
            botonEliminar.setVisibility(GONE);
            listaMensaje.add("- Eliminar un reporte respectivamente.\n\n");
        }


        if(Descargar == false) {
            botonDescargar.setVisibility(GONE);
            listaMensaje.add("- Descargar un reporte respectivamente.\n\n");
        }


        if(Leer != true || Crear != true || Actualizar != true || Eliminar != true || Descargar != true) {
            if(listaMensaje.size() == 4) {
                scrollHorizontalBotones.setVisibility(GONE);
            }

            if(mensajeReportesTiempo != true) {
                for(int i = 0; i < listaMensaje.size(); i++) {
                    mensajeProveniente += listaMensaje.get(i);
                }

                AlertDialog.Builder construirAlertaCrear = new AlertDialog.Builder(getActivity());
                construirAlertaCrear.setIcon(R.drawable.icono_error);
                construirAlertaCrear.setMessage("Pero no tienes la autorización necesaria para: \n\n" + mensajeProveniente + "Por favor, intentelo más tarde.")
                        .setTitle("¡Lo sentimos!");

                construirAlertaCrear.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajeReportesTiempo = true;
                    }
                });

                AlertDialog ejecutarMensajeCrear = construirAlertaCrear.create();
                ejecutarMensajeCrear.show();
            }
        }


        //El 5 se refiere a que el usuario(a) que inicio sesión si esta autorizado(a).
        return 5;
    }


    /* Metodo que sirve para buscar los permisos de tiempo dentro de la aplicación -
     * móvil respectivamente. */
    private void BuscarPermisosTiempo(String tokenAcceso, String tokenRefrescado, List<ExtensionPermisoTiempoEntitie> listaDatos,
                                      String textoIngresado) {
        try {
            List<ExtensionPermisoTiempoEntitie> datosFiltrados = new ArrayList<>();

            if (textoIngresado.isEmpty() || textoIngresado.equals("true")) {
                datosFiltrados.addAll(listaDatos);
                MostrarPermisosTiempo(tokenAcceso, tokenRefrescado, datosFiltrados, false);

            } else {
                for (ExtensionPermisoTiempoEntitie permisoTiempoEntitie : listaDatos) {
                    String nombreEmpleado = permisoTiempoEntitie.getNombre().toLowerCase().trim();

                    if (nombreEmpleado.contains(textoIngresado.toLowerCase().trim())) {
                        datosFiltrados.add(permisoTiempoEntitie);
                    }
                }

                if(datosFiltrados.isEmpty()) {
                    AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                    construirAlerta.setIcon(R.drawable.icono_advertencia);
                    construirAlerta.setMessage("Pero no se pudo encontrar el permiso de tiempo debido a que existen datos incorrectos o porque el registro no existe como tal. \n\nPor favor, corriga los errores e intentelo de nuevo.")
                            .setTitle("¡Lo sentimos!");

                    construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {}});

                    AlertDialog ejecutarMensaje = construirAlerta.create();
                    ejecutarMensaje.show();

                    MostrarPermisosTiempo(tokenAcceso, tokenRefrescado, datosFiltrados, false);

                } else {
                    MostrarPermisosTiempo(tokenAcceso, tokenRefrescado, datosFiltrados, true);
                }
            }

        } catch (Exception error) {
            buscadorReportesTiempo.setVisibility(GONE);
            botonCrear.setVisibility(View.GONE);
            botonActualizar.setVisibility(View.GONE);
            botonEliminar.setVisibility(View.GONE);
            botonDescargar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontal.setVisibility(View.GONE);
            scrollHorizontalReportesPDF.setVisibility(View.GONE);

            logitoReportesTiempo.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoReportesTiempo.setImageResource(R.drawable.icono_contenido_no_disponible);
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


    /* Metodo que sirve para mostrar todos los permisos de tiempo para generar los reportes -
     * dentro de la aplicación móvil respectivamente. */
    private void MostrarPermisosTiempo(String tokenAcceso, String tokenRefrescado, List<ExtensionPermisoTiempoEntitie> listaActualizada,
                                       Boolean autorizacion) {

        /* Aqui lo que se valida es si el usuario(a) puede usar o no el token refrescado, de -
         * forma que asi se pueda tener un buen manejo en cuanto al uso de los tokens, ya que -
         * como tal el que se debe de usar en primera instancia es el token de acceso. */
        if(reporteTiempo_PermitirTokenRefrescado == false) {
            permisoTiempoInterface = ConexionAPI.Conexion_API_Permiso_Tiempo(getActivity(), false);

        } else {
            permisoTiempoInterface = ConexionAPI.Conexion_API_Permiso_Tiempo(getActivity(), true);
        }

        /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para obtener todos los -
         * permisos de tiempo desde el API. */
        Call<List<ExtensionPermisoTiempoEntitie>> mostrarPermisosTiempo = permisoTiempoInterface.obtenerPermisosTiempo(tokenAcceso, tokenRefrescado);

        mostrarPermisosTiempo.enqueue(new Callback<List<ExtensionPermisoTiempoEntitie>>() {
            @Override
            public void onResponse(Call<List<ExtensionPermisoTiempoEntitie>> call, Response<List<ExtensionPermisoTiempoEntitie>> response) {
                if (response.isSuccessful()) {
                    //Se resetean las variables:
                    Boolean mostrarInfoDefecto = false;
                    tblTablaReportesTiempo.removeAllViews();
                    tbrPrimeraFila.setVisibility(GONE);
                    botonSeleccion.setVisibility(GONE);

                    /* Aqui lo que se hace es ordenar los datos recibidos por medio -
                     * del nombre. */
                    datosOrdenados = response.body();
                    datosOrdenados.sort(new Comparator<ExtensionPermisoTiempoEntitie>() {
                        @Override
                        public int compare(ExtensionPermisoTiempoEntitie o1, ExtensionPermisoTiempoEntitie o2) {
                            return o1.getNombre().compareToIgnoreCase(o2.getNombre());
                        }
                    });

                    /* Aqui lo que se esta haciendo es validar si el usuario(a) utilizo o no el botón de -
                     * búsqueda, de forma que muestre la información de aquello a lo que consulto. Pero, -
                     * si resulta que la autorización es un falso, entonces quiere decir que no busco nada, -
                     * por lo que se mostraria la información sin ningún tipo de cambio respectivo. */
                    if(autorizacion != false) {
                        tblTablaReportesTiempo.removeAllViews();

                        for (int i = 0; i < listaActualizada.size(); i++) {
                            nuevaFila = new TableRow(getActivity());
                            nuevaFila.setBackground(getActivity().getDrawable(R.drawable.border_table));
                            campoCheckBox = new CheckBox(getActivity());
                            campoNombre = new TextView(getActivity());
                            campoApellidos = new TextView(getActivity());
                            campoCedula = new TextView(getActivity());
                            campoDepartamento = new TextView(getActivity());
                            campoTipoPermiso = new TextView(getActivity());
                            campoDescripcion = new TextView(getActivity());
                            campoFechaAsignacion = new TextView(getActivity());
                            campoFechaFinalizacion = new TextView(getActivity());
                            mostrarInfoDefecto = true;

                            LargoContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 350);
                            AnchoContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 180);
                            LargoCheckBox = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 30);
                            AnchoCheckBox = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 30);
                            TamañoLetraContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_SP, 10);

                            parametrosContenido = new TableRow.LayoutParams(LargoContenido, AnchoContenido);
                            parametrosCheckBox = new TableRow.LayoutParams(LargoCheckBox, AnchoCheckBox);
                            margenContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, -1);
                            margenCheckBox = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 7);
                            margenTop = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 5);

                            paddingStartContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 11);
                            paddingEndContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 5);
                            paddingTopContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 5);

                            parametrosContenido.setMarginStart(margenContenido);
                            parametrosCheckBox.setMarginStart(margenCheckBox);
                            parametrosCheckBox.setMarginEnd(margenCheckBox);

                            ExtensionPermisoTiempoEntitie permisoTiempoEntitie = listaActualizada.get(i);
                            String Nombre = permisoTiempoEntitie.getNombre().trim();
                            String Apellidos = permisoTiempoEntitie.getApellido_1().trim() + " " + permisoTiempoEntitie.getApellido_2().trim();
                            String Cedula = permisoTiempoEntitie.getCedula().trim();
                            String Departamento = permisoTiempoEntitie.getDepartamento().trim();
                            String TipoPermiso = permisoTiempoEntitie.getTipoPermiso().trim();
                            String Descripcion = permisoTiempoEntitie.getDescripcion().trim();
                            String FechaAsignacion = permisoTiempoEntitie.getFechaAsignacion().trim().replace("T", " ");
                            String FechaFinalizacion = permisoTiempoEntitie.getFechaFinalizacion().trim().replace("T", " ");

                            campoCheckBox.setWidth(LargoCheckBox);
                            campoCheckBox.setHeight(AnchoCheckBox);
                            campoCheckBox.setLayoutParams(parametrosCheckBox);
                            campoCheckBox.setTop(margenTop);
                            campoCheckBox.setPaddingRelative(0, paddingTopContenido, 0, 0);
                            campoCheckBox.setButtonTintList(ColorStateList.valueOf(Color.BLACK));
                            campoCheckBox.setTag(permisoTiempoEntitie);

                            campoNombre.setText(Nombre);
                            campoNombre.setWidth(LargoContenido);
                            campoNombre.setHeight(AnchoContenido);
                            campoNombre.setLayoutParams(parametrosContenido);
                            campoNombre.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoNombre.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoNombre.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoNombre.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoNombre.setTextColor(Color.BLACK);
                            campoNombre.setTextSize(TamañoLetraContenido);

                            campoApellidos.setText(Apellidos);
                            campoApellidos.setWidth(LargoContenido);
                            campoApellidos.setHeight(AnchoContenido);
                            campoApellidos.setLayoutParams(parametrosContenido);
                            campoApellidos.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoApellidos.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoApellidos.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoApellidos.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoApellidos.setTextColor(Color.BLACK);
                            campoApellidos.setTextSize(TamañoLetraContenido);

                            campoCedula.setText(Cedula);
                            campoCedula.setWidth(LargoContenido);
                            campoCedula.setHeight(AnchoContenido);
                            campoCedula.setLayoutParams(parametrosContenido);
                            campoCedula.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoCedula.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoCedula.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoCedula.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoCedula.setTextColor(Color.BLACK);
                            campoCedula.setTextSize(TamañoLetraContenido);

                            campoDepartamento.setText(Departamento);
                            campoDepartamento.setWidth(LargoContenido);
                            campoDepartamento.setHeight(AnchoContenido);
                            campoDepartamento.setLayoutParams(parametrosContenido);
                            campoDepartamento.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoDepartamento.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoDepartamento.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoDepartamento.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoDepartamento.setTextColor(Color.BLACK);
                            campoDepartamento.setTextSize(TamañoLetraContenido);

                            campoTipoPermiso.setText(TipoPermiso);
                            campoTipoPermiso.setWidth(LargoContenido);
                            campoTipoPermiso.setHeight(AnchoContenido);
                            campoTipoPermiso.setLayoutParams(parametrosContenido);
                            campoTipoPermiso.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoTipoPermiso.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoTipoPermiso.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoTipoPermiso.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoTipoPermiso.setTextColor(Color.BLACK);
                            campoTipoPermiso.setTextSize(TamañoLetraContenido);

                            campoDescripcion.setText(Descripcion);
                            campoDescripcion.setWidth(LargoContenido);
                            campoDescripcion.setHeight(AnchoContenido);
                            campoDescripcion.setLayoutParams(parametrosContenido);
                            campoDescripcion.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoDescripcion.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoDescripcion.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoDescripcion.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoDescripcion.setTextColor(Color.BLACK);
                            campoDescripcion.setTextSize(TamañoLetraContenido);

                            campoFechaAsignacion.setText(FechaAsignacion);
                            campoFechaAsignacion.setWidth(LargoContenido);
                            campoFechaAsignacion.setHeight(AnchoContenido);
                            campoFechaAsignacion.setLayoutParams(parametrosContenido);
                            campoFechaAsignacion.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoFechaAsignacion.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoFechaAsignacion.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoFechaAsignacion.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoFechaAsignacion.setTextColor(Color.BLACK);
                            campoFechaAsignacion.setTextSize(TamañoLetraContenido);

                            campoFechaFinalizacion.setText(FechaFinalizacion);
                            campoFechaFinalizacion.setWidth(LargoContenido);
                            campoFechaFinalizacion.setHeight(AnchoContenido);
                            campoFechaFinalizacion.setLayoutParams(parametrosContenido);
                            campoFechaFinalizacion.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoFechaFinalizacion.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoFechaFinalizacion.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoFechaFinalizacion.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoFechaFinalizacion.setTextColor(Color.BLACK);
                            campoFechaFinalizacion.setTextSize(TamañoLetraContenido);

                            nuevaFila.addView(campoCheckBox);
                            nuevaFila.addView(campoNombre);
                            nuevaFila.addView(campoApellidos);
                            nuevaFila.addView(campoCedula);
                            nuevaFila.addView(campoDepartamento);
                            nuevaFila.addView(campoTipoPermiso);
                            nuevaFila.addView(campoDescripcion);
                            nuevaFila.addView(campoFechaAsignacion);
                            nuevaFila.addView(campoFechaFinalizacion);
                            tblTablaReportesTiempo.addView(nuevaFila);
                        }

                        if (mostrarInfoDefecto != true) {
                            tbrPrimeraFila.setVisibility(VISIBLE);
                            tblTablaReportesTiempo.addView(tbrPrimeraFila);
                            botonSeleccion.setVisibility(VISIBLE);
                        }

                    } else {
                        tblTablaReportesTiempo.removeAllViews();

                        for (int i = 0; i < response.body().size(); i++) {
                            nuevaFila = new TableRow(getActivity());
                            nuevaFila.setBackground(getActivity().getDrawable(R.drawable.border_table));
                            campoCheckBox = new CheckBox(getActivity());
                            campoNombre = new TextView(getActivity());
                            campoApellidos = new TextView(getActivity());
                            campoCedula = new TextView(getActivity());
                            campoDepartamento = new TextView(getActivity());
                            campoTipoPermiso = new TextView(getActivity());
                            campoDescripcion = new TextView(getActivity());
                            campoFechaAsignacion = new TextView(getActivity());
                            campoFechaFinalizacion = new TextView(getActivity());
                            mostrarInfoDefecto = true;

                            LargoContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 350);
                            AnchoContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 180);
                            LargoCheckBox = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 30);
                            AnchoCheckBox = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 30);
                            TamañoLetraContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_SP, 10);

                            parametrosContenido = new TableRow.LayoutParams(LargoContenido, AnchoContenido);
                            parametrosCheckBox = new TableRow.LayoutParams(LargoCheckBox, AnchoCheckBox);
                            margenContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, -1);
                            margenCheckBox = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 7);
                            margenTop = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 5);

                            paddingStartContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 11);
                            paddingEndContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 5);
                            paddingTopContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 5);

                            parametrosContenido.setMarginStart(margenContenido);
                            parametrosCheckBox.setMarginStart(margenCheckBox);
                            parametrosCheckBox.setMarginEnd(margenCheckBox);

                            ExtensionPermisoTiempoEntitie permisoTiempoEntitie = datosOrdenados.get(i);
                            String Nombre = permisoTiempoEntitie.getNombre().trim();
                            String Apellidos = permisoTiempoEntitie.getApellido_1().trim() + " " + permisoTiempoEntitie.getApellido_2().trim();
                            String Cedula = permisoTiempoEntitie.getCedula().trim();
                            String Departamento = permisoTiempoEntitie.getDepartamento().trim();
                            String TipoPermiso = permisoTiempoEntitie.getTipoPermiso().trim();
                            String Descripcion = permisoTiempoEntitie.getDescripcion().trim();
                            String FechaAsignacion = permisoTiempoEntitie.getFechaAsignacion().trim().replace("T", " ");
                            String FechaFinalizacion = permisoTiempoEntitie.getFechaFinalizacion().trim().replace("T", " ");

                            campoCheckBox.setWidth(LargoCheckBox);
                            campoCheckBox.setHeight(AnchoCheckBox);
                            campoCheckBox.setLayoutParams(parametrosCheckBox);
                            campoCheckBox.setTop(margenTop);
                            campoCheckBox.setPaddingRelative(0, paddingTopContenido, 0, 0);
                            campoCheckBox.setButtonTintList(ColorStateList.valueOf(Color.BLACK));
                            campoCheckBox.setTag(permisoTiempoEntitie);

                            campoNombre.setText(Nombre);
                            campoNombre.setWidth(LargoContenido);
                            campoNombre.setHeight(AnchoContenido);
                            campoNombre.setLayoutParams(parametrosContenido);
                            campoNombre.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoNombre.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoNombre.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoNombre.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoNombre.setTextColor(Color.BLACK);
                            campoNombre.setTextSize(TamañoLetraContenido);

                            campoApellidos.setText(Apellidos);
                            campoApellidos.setWidth(LargoContenido);
                            campoApellidos.setHeight(AnchoContenido);
                            campoApellidos.setLayoutParams(parametrosContenido);
                            campoApellidos.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoApellidos.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoApellidos.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoApellidos.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoApellidos.setTextColor(Color.BLACK);
                            campoApellidos.setTextSize(TamañoLetraContenido);

                            campoCedula.setText(Cedula);
                            campoCedula.setWidth(LargoContenido);
                            campoCedula.setHeight(AnchoContenido);
                            campoCedula.setLayoutParams(parametrosContenido);
                            campoCedula.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoCedula.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoCedula.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoCedula.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoCedula.setTextColor(Color.BLACK);
                            campoCedula.setTextSize(TamañoLetraContenido);

                            campoDepartamento.setText(Departamento);
                            campoDepartamento.setWidth(LargoContenido);
                            campoDepartamento.setHeight(AnchoContenido);
                            campoDepartamento.setLayoutParams(parametrosContenido);
                            campoDepartamento.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoDepartamento.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoDepartamento.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoDepartamento.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoDepartamento.setTextColor(Color.BLACK);
                            campoDepartamento.setTextSize(TamañoLetraContenido);

                            campoTipoPermiso.setText(TipoPermiso);
                            campoTipoPermiso.setWidth(LargoContenido);
                            campoTipoPermiso.setHeight(AnchoContenido);
                            campoTipoPermiso.setLayoutParams(parametrosContenido);
                            campoTipoPermiso.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoTipoPermiso.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoTipoPermiso.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoTipoPermiso.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoTipoPermiso.setTextColor(Color.BLACK);
                            campoTipoPermiso.setTextSize(TamañoLetraContenido);

                            campoDescripcion.setText(Descripcion);
                            campoDescripcion.setWidth(LargoContenido);
                            campoDescripcion.setHeight(AnchoContenido);
                            campoDescripcion.setLayoutParams(parametrosContenido);
                            campoDescripcion.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoDescripcion.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoDescripcion.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoDescripcion.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoDescripcion.setTextColor(Color.BLACK);
                            campoDescripcion.setTextSize(TamañoLetraContenido);

                            campoFechaAsignacion.setText(FechaAsignacion);
                            campoFechaAsignacion.setWidth(LargoContenido);
                            campoFechaAsignacion.setHeight(AnchoContenido);
                            campoFechaAsignacion.setLayoutParams(parametrosContenido);
                            campoFechaAsignacion.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoFechaAsignacion.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoFechaAsignacion.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoFechaAsignacion.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoFechaAsignacion.setTextColor(Color.BLACK);
                            campoFechaAsignacion.setTextSize(TamañoLetraContenido);

                            campoFechaFinalizacion.setText(FechaFinalizacion);
                            campoFechaFinalizacion.setWidth(LargoContenido);
                            campoFechaFinalizacion.setHeight(AnchoContenido);
                            campoFechaFinalizacion.setLayoutParams(parametrosContenido);
                            campoFechaFinalizacion.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoFechaFinalizacion.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoFechaFinalizacion.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoFechaFinalizacion.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoFechaFinalizacion.setTextColor(Color.BLACK);
                            campoFechaFinalizacion.setTextSize(TamañoLetraContenido);

                            nuevaFila.addView(campoCheckBox);
                            nuevaFila.addView(campoNombre);
                            nuevaFila.addView(campoApellidos);
                            nuevaFila.addView(campoCedula);
                            nuevaFila.addView(campoDepartamento);
                            nuevaFila.addView(campoTipoPermiso);
                            nuevaFila.addView(campoDescripcion);
                            nuevaFila.addView(campoFechaAsignacion);
                            nuevaFila.addView(campoFechaFinalizacion);
                            tblTablaReportesTiempo.addView(nuevaFila);
                        }

                        if (mostrarInfoDefecto != true) {
                            tbrPrimeraFila.setVisibility(VISIBLE);
                            tblTablaReportesTiempo.addView(tbrPrimeraFila);
                            botonSeleccion.setVisibility(VISIBLE);
                        }
                    }

                } else {
                    try {
                        /* Esto permite leer el error del Body, de modo -
                         * que sirva en el debug. */
                        String error = response.errorBody().string();
                        int errorRaw = response.raw().code();

                        if(errorRaw == 401) {
                            reporteTiempo_PermitirTokenRefrescado = true;
                            error = " Se finalizo la sesión de su cuenta.";
                        }

                        buscadorReportesTiempo.setVisibility(GONE);
                        botonCrear.setVisibility(View.GONE);
                        botonActualizar.setVisibility(View.GONE);
                        botonEliminar.setVisibility(View.GONE);
                        botonDescargar.setVisibility(View.GONE);

                        scrollHorizontalBotones.setVisibility(View.GONE);
                        scrollHorizontal.setVisibility(View.GONE);
                        scrollHorizontalReportesPDF.setVisibility(View.GONE);

                        logitoReportesTiempo.setVisibility(VISIBLE);
                        txtMensaje.setVisibility(VISIBLE);

                        logitoReportesTiempo.setImageResource(R.drawable.icono_contenido_no_disponible);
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
                        buscadorReportesTiempo.setVisibility(GONE);
                        botonCrear.setVisibility(View.GONE);
                        botonActualizar.setVisibility(View.GONE);
                        botonEliminar.setVisibility(View.GONE);
                        botonDescargar.setVisibility(View.GONE);

                        scrollHorizontalBotones.setVisibility(View.GONE);
                        scrollHorizontal.setVisibility(View.GONE);
                        scrollHorizontalReportesPDF.setVisibility(View.GONE);

                        logitoReportesTiempo.setVisibility(VISIBLE);
                        txtMensaje.setVisibility(VISIBLE);

                        logitoReportesTiempo.setImageResource(R.drawable.icono_contenido_no_disponible);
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
            public void onFailure(Call<List<ExtensionPermisoTiempoEntitie>> call, Throwable t) {
                /* Sirve para ver en que fallo, el usuario(a) no lo debe ver:
                 * Toast.makeText(getActivity(), t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                buscadorReportesTiempo.setVisibility(GONE);
                botonCrear.setVisibility(View.GONE);
                botonActualizar.setVisibility(View.GONE);
                botonEliminar.setVisibility(View.GONE);
                botonDescargar.setVisibility(View.GONE);

                scrollHorizontalBotones.setVisibility(View.GONE);
                scrollHorizontal.setVisibility(View.GONE);
                scrollHorizontalReportesPDF.setVisibility(View.GONE);

                logitoReportesTiempo.setVisibility(VISIBLE);
                txtMensaje.setVisibility(VISIBLE);

                logitoReportesTiempo.setImageResource(R.drawable.icono_contenido_no_disponible);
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


    /* Metodo que sirve para mostrar todos los reportes de tiempo -
     * dentro de la aplicación móvil respectivamente. */
    private void MostrarReportesTiempo() {
        try {
            //Se resetean las variables:
            tblTablaReportesPDF.removeAllViews();

            /* Aqui se valida si la lista tiene los reportes de tiempo, si no entonces -
             * simplemente mostrara el diseño que se coloco por defecto. */
            if(documentosPDFTiempo.isEmpty()) {
                tblTablaReportesPDF.addView(tbrPrimeraFilaReportesPDF);
            }

            for (int i = 0; i < documentosPDFTiempo.size(); i++) {
                filaGuardada = new TableRow(getActivity());
                filaGuardada.setBackground(getActivity().getDrawable(R.drawable.border_table));
                campoCheckBoxReporte = new CheckBox(getActivity());
                campoNumeroReporte = new TextView(getActivity());
                campoReporteTiempo = new TextView(getActivity());

                LargoNumeroReporte = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 80);
                AnchoNumeroReporte = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 150);
                LargoContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 950);
                AnchoContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 150);
                LargoCheckBox = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 30);
                AnchoCheckBox = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 30);
                TamañoLetraContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_SP, 10);

                parametrosNumeroReporte = new TableRow.LayoutParams(LargoNumeroReporte, AnchoNumeroReporte);
                parametrosContenido = new TableRow.LayoutParams(LargoContenido, AnchoContenido);
                parametrosCheckBox = new TableRow.LayoutParams(LargoCheckBox, AnchoCheckBox);

                margenContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, -1);
                margenCheckBox = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 7);
                margenTop = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 5);

                paddingStartContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 11);
                paddingEndContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 5);
                paddingStartCheckBox = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 7);
                paddingTopContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 5);

                parametrosNumeroReporte.setMarginStart(margenContenido);
                parametrosContenido.setMarginStart(margenContenido);
                parametrosCheckBox.setMarginStart(margenCheckBox);
                parametrosCheckBox.setMarginEnd(margenCheckBox);

                ReportePermisoTiempoEntitie ReporteTiempo = documentosPDFTiempo.get(i);
                String numeroReporte = ReporteTiempo.getNumeroDocumento().trim();
                String documentoPDF = ReporteTiempo.getDocumentoPDF().trim();

                campoCheckBoxReporte.setWidth(LargoCheckBox);
                campoCheckBoxReporte.setHeight(AnchoCheckBox);
                campoCheckBoxReporte.setLayoutParams(parametrosCheckBox);
                campoCheckBoxReporte.setTop(margenTop);
                campoCheckBoxReporte.setPaddingRelative(0, paddingTopContenido, 0, 0);
                campoCheckBoxReporte.setButtonTintList(ColorStateList.valueOf(Color.BLACK));
                campoCheckBoxReporte.setTag(ReporteTiempo);

                campoNumeroReporte.setText(numeroReporte);
                campoNumeroReporte.setWidth(LargoContenido);
                campoNumeroReporte.setHeight(AnchoContenido);
                campoNumeroReporte.setLayoutParams(parametrosNumeroReporte);
                campoNumeroReporte.setPaddingRelative(0, paddingTopContenido, paddingEndContenido, 0);
                campoNumeroReporte.setTextAlignment(TEXT_ALIGNMENT_CENTER);
                campoNumeroReporte.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC);
                campoNumeroReporte.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                campoNumeroReporte.setTextColor(Color.BLACK);
                campoNumeroReporte.setTextSize(TamañoLetraContenido);

                campoReporteTiempo.setText(documentoPDF);
                campoReporteTiempo.setWidth(LargoContenido);
                campoReporteTiempo.setHeight(AnchoContenido);
                campoReporteTiempo.setLayoutParams(parametrosContenido);
                campoReporteTiempo.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                campoReporteTiempo.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                campoReporteTiempo.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                campoReporteTiempo.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                campoReporteTiempo.setTextColor(Color.BLACK);
                campoReporteTiempo.setTextSize(TamañoLetraContenido);

                filaGuardada.addView(campoCheckBoxReporte);
                filaGuardada.addView(campoNumeroReporte);
                filaGuardada.addView(campoReporteTiempo);
                tblTablaReportesPDF.addView(filaGuardada);
            }

        } catch (Exception error) {
            buscadorReportesTiempo.setVisibility(GONE);
            botonCrear.setVisibility(View.GONE);
            botonActualizar.setVisibility(View.GONE);
            botonEliminar.setVisibility(View.GONE);
            botonDescargar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontal.setVisibility(View.GONE);
            scrollHorizontalReportesPDF.setVisibility(View.GONE);

            logitoReportesTiempo.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoReportesTiempo.setImageResource(R.drawable.icono_contenido_no_disponible);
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


    /* Metodo que sirve para parsear las propiedades utilizadas para que sean acordes -
     * a las mismas que fueron colocadas dentro de su layout respectivo. */
    private Integer ConvertirPropiedades(int tipoPropiedad, int tamañoPropiedad) {
        int resultado = 0;

        if (tipoPropiedad == TypedValue.COMPLEX_UNIT_DIP) {
            resultado = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, tamañoPropiedad,
                    getResources().getDisplayMetrics());
        }

        if(tipoPropiedad == TypedValue.COMPLEX_UNIT_SP) {
            resultado = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, tamañoPropiedad,
                    getResources().getDisplayMetrics());
        }

        return resultado;
    }


    /* Metodo que sirve para llevar el usuario(a) hacia la vista de generar -
     * un reporte de tiempo respectivamente. */
    private void VistaGenerarReportesTiempo() {
        try {
            /* Aqui lo que esta haciendo es recorrer toda la tabla en donde están los permisos de -
             * tiempo, para buscar aquellos datos que fueron seleccionados por el usuario(a). */
            Integer cantidadChecks = 0;
            ExtensionPermisoTiempoEntitie datoSeleccionado = null;

            for (int i = 0; i < tblTablaReportesTiempo.getChildCount(); i++) {
                TableRow registroDatos = (TableRow) tblTablaReportesTiempo.getChildAt(i);
                CheckBox seleccionDato = (CheckBox) registroDatos.getChildAt(0);

                if (seleccionDato.isChecked()) {
                    cantidadChecks += 1;
                    datoSeleccionado = (ExtensionPermisoTiempoEntitie) seleccionDato.getTag();
                    Lista_Tabla.add(datoSeleccionado);
                }
            }


            /* Aqui valida si realmente el usuario(a) selecciono un permiso de tiempo.
             * NOTA: Aqui no se valida si es igual a uno porque la idea es permitirle al usuario(a) la opción -
             * de elegir más de un permiso de tiempo para el reporte que quiere generar. */
            if (cantidadChecks != 0 && datoSeleccionado != null) {
                Intent intentReporteTiempo = new Intent(getActivity(), ReportePermisoTiempoGenerarActivity.class);

                intentReporteTiempo.putParcelableArrayListExtra("Tabla_ReportesTiempo_Guardado", Lista_Tabla);

                startActivity(intentReporteTiempo);

                getActivity().finish();

            } else {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero en este momento no es posible generar el reporte debido a que no se selecciono ningún dato.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }

        } catch(Exception error) {
            buscadorReportesTiempo.setVisibility(GONE);
            botonCrear.setVisibility(View.GONE);
            botonActualizar.setVisibility(View.GONE);
            botonEliminar.setVisibility(View.GONE);
            botonDescargar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontal.setVisibility(View.GONE);
            scrollHorizontalReportesPDF.setVisibility(View.GONE);

            logitoReportesTiempo.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoReportesTiempo.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible generar el reporte en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }


    /* Metodo que sirve para llevar el usuario(a) hacia la vista de editar -
     * un reporte de tiempo respectivamente. */
    private void VistaEditarReportesTiempo() {
        try {
            Integer cantidadChecks = 0;
            ReportePermisoTiempoEntitie datoSeleccionado = null;

            for(int i = 0; i < tblTablaReportesPDF.getChildCount(); i++) {
                TableRow reportesDatos = (TableRow) tblTablaReportesPDF.getChildAt(i);
                CheckBox seleccionReportes = (CheckBox) reportesDatos.getChildAt(0);


                if(seleccionReportes.isChecked()) {
                    cantidadChecks++;
                    datoSeleccionado = (ReportePermisoTiempoEntitie) seleccionReportes.getTag();
                }
            }


            if (cantidadChecks == 1 && datoSeleccionado != null && respaldoReporteTiempo != null) {
                ArrayList<ExtensionPermisoTiempoEntitie> listaDatos = new ArrayList<>();
                Uri reporteSeleccionado = Uri.parse(datoSeleccionado.getDocumentoPDF());
                String idReporteSeleccionado = datoSeleccionado.getNumeroDocumento();

                /* Aqui lo que se esta haciendo es recorrer toda la lista de los datos utilizados para -
                 * generar (o modificar) los reportes de tiempo, de forma que ahora se valide cual de -
                 * todos ellos es el que coincide con el reporte de tiempo seleccionado y así pasar -
                 * los datos que se utilizaron. */
                for(ExtensionReportePermisoTiempoEntitie listaReporte : respaldoReporteTiempo) {
                    Uri documentoPDF_Recorrido = listaReporte.getDocumentoPDF();

                    if(documentoPDF_Recorrido.equals(reporteSeleccionado)) {
                        for(int i = 0; i < listaReporte.getListaDatos_DocumentoPDF().size(); i++) {
                            listaDatos.add(listaReporte.getListaDatos_DocumentoPDF().get(i));
                        }
                    }
                }


                /* NOTA: Aqui se le pasa el id del reporte de tiempo que se selecciono para que el sistema -
                 * pueda saber cual fue el reporte que se llego a editar, de manera que se pueda evitar -
                 * algún error respectivamente. */
                Intent intentReporteEditarTiempo = new Intent(getActivity(), ReportePermisoTiempoEditarActivity.class);
                intentReporteEditarTiempo.putParcelableArrayListExtra("ListaDatos_DocumentoPDF_Seleccionado", listaDatos);
                intentReporteEditarTiempo.putExtra("Documento_PDF_Seleccionado", reporteSeleccionado.toString());
                intentReporteEditarTiempo.putExtra("idDocumento_PDF_Seleccionado", idReporteSeleccionado);

                startActivity(intentReporteEditarTiempo);

                getActivity().finish();

            } else {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero en este momento no es posible actualizar el reporte debido a que selecciono más de un dato o que incluso no se selecciono ninguno.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }

        } catch (Exception error) {
            buscadorReportesTiempo.setVisibility(GONE);
            botonCrear.setVisibility(View.GONE);
            botonActualizar.setVisibility(View.GONE);
            botonEliminar.setVisibility(View.GONE);
            botonDescargar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontal.setVisibility(View.GONE);
            scrollHorizontalReportesPDF.setVisibility(View.GONE);

            logitoReportesTiempo.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoReportesTiempo.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible actualizar el reporte en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }


    //Metodo que sirve para eliminar un reporte de tiempo respectivamente.
    private void EliminarReportesTiempo() {
        try {
            Integer cantidadChecks = 0;
            ReportePermisoTiempoEntitie datoSeleccionado = null;

            for(int i = 0; i < tblTablaReportesPDF.getChildCount(); i++) {
                TableRow reportesDatos = (TableRow) tblTablaReportesPDF.getChildAt(i);
                CheckBox seleccionReportes = (CheckBox) reportesDatos.getChildAt(0);


                if(seleccionReportes.isChecked()) {
                    cantidadChecks++;
                    datoSeleccionado = (ReportePermisoTiempoEntitie) seleccionReportes.getTag();
                }
            }


            if(cantidadChecks == 1 && datoSeleccionado != null) {
                Uri datoEliminar = Uri.parse(datoSeleccionado.getDocumentoPDF());
                ExtensionReportePermisoTiempoEntitie respaldoDatoEliminar = null;

                /* Aqui lo que se esta haciendo es recorrer toda la lista de los datos utilizados para -
                 * generar (o modificar) los reportes de tiempo, de forma que ahora se valide cual de -
                 * todos ellos es el que coincide con el reporte de tiempo seleccionado y así obtener ese -
                 * dato que contiene el documento PDF y la lista de datos, para así poder eliminarlos de -
                 * manera definitiva respectivamente. */
                for(ExtensionReportePermisoTiempoEntitie listaReporte : respaldoReporteTiempo) {
                    Uri documentoPDF_Recorrido = listaReporte.getDocumentoPDF();

                    if(documentoPDF_Recorrido.equals(datoEliminar)) {
                        respaldoDatoEliminar = listaReporte;
                    }
                }


                documentosPDFTiempo.remove(datoSeleccionado);
                respaldoReporteTiempo.remove(respaldoDatoEliminar);
                MostrarReportesTiempo();

            } else {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero en este momento no es posible eliminar el reporte debido a que selecciono más de un dato o que incluso no se selecciono ninguno.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }

        } catch (Exception error) {
            buscadorReportesTiempo.setVisibility(GONE);
            botonCrear.setVisibility(View.GONE);
            botonActualizar.setVisibility(View.GONE);
            botonEliminar.setVisibility(View.GONE);
            botonDescargar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontal.setVisibility(View.GONE);
            scrollHorizontalReportesPDF.setVisibility(View.GONE);

            logitoReportesTiempo.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoReportesTiempo.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible eliminar el reporte en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }


    //Metodo que sirve para descargar un reporte de tiempo respectivamente.
    private void DescargarDocumentoPDF() {
        try {
            Integer cantidadChecks = 0;
            ReportePermisoTiempoEntitie datoSeleccionado = null;

            for (int i = 0; i < tblTablaReportesPDF.getChildCount(); i++) {
                TableRow registroDatos = (TableRow) tblTablaReportesPDF.getChildAt(i);
                CheckBox seleccionDato = (CheckBox) registroDatos.getChildAt(0);


                if (seleccionDato.isChecked()) {
                    cantidadChecks++;
                    datoSeleccionado = (ReportePermisoTiempoEntitie) seleccionDato.getTag();
                }
            }


            if (cantidadChecks == 1 && datoSeleccionado != null) {
                Uri documentoDescargar = Uri.parse(datoSeleccionado.getDocumentoPDF());

                //Esto es para poder leer y acceder al URI del documento PDF que fue seleccionado(a):
                InputStream lector = getActivity().getContentResolver().openInputStream(documentoDescargar);
                byte[] documentoPDF = null;

                //Esto es para que se pueda ejecutar bien en versiones de Android 13 en adelante.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    documentoPDF = lector.readAllBytes();
                }


                /* Aqui lo que se esta haciendo es crear un archivo privado en la aplicación, pero dirigido al -
                 * almacenamiento externo. Además, se coloco un null en: getExternalFilesDir(), para que pueda -
                 * traer la raiz de los archivos que contiene la aplicación móvil respectivamente.
                 *
                 * Ahora, con el "Reporte-PermisosTiempo-MuniTurrialba.pdf", es unicamente el nombre que va a llevar -
                 * ese archivo como tal. */
                File archivoPDF = new File(getActivity().getExternalFilesDir(null), "Reporte-PermisosTiempo-MuniTurrialba.pdf");

                /* Aqui lo que se esta haciendo es usar un FileOutputStream para poder leer el archivo que se -
                 * acaba de crear, de forma que, se pueda colocar toda la información sobre el documento PDF -
                 * que se creo temporalmente. Además, se coloco un: flush() para que todos los datos se fueran -
                 * directamente al archivo que se creo, de forma que asi se pueda evitar que los datos del documento -
                 * PDF se pierdan respectivamente.
                 *
                 * Ahora, también se coloco un close() para poder cerrar el lector y que no quedara abierto. */
                FileOutputStream lectorArchivo = new FileOutputStream(archivoPDF);
                lectorArchivo.write(documentoPDF);
                lectorArchivo.flush();
                lectorArchivo.close();

                /* Aqui lo que se esta haciendo es obtener el URI que contiene la ruta del documento PDF de una -
                 * forma segura, de forma que, ahora se pueda compartir con otras aplicaciones para ver dicho -
                 * documento.
                 *
                 * Ahora, cabe aclarar que lo que se puso en el código: "getPackageName() + ".provider"" es para -
                 * poder construir la autoridad que fue definida en el manifest de una forma más dinamica, evitando -
                 * así que surja alguna inconsistencia a la hora de econtrarlo. Ya que dicha autoridad es la que tiene -
                 * el permiso de los file providers (además del XML con las rutas de los archivos), sin eso, prácticamente -
                 * no se podria compartir el URI hacia otros archivos, pese que ya este dicho URI en funcionamiento. */
                Uri uri = FileProvider.getUriForFile(getActivity(), getActivity().getApplicationContext().
                        getPackageName() + ".provider", archivoPDF);

                /* Aqui lo que se esta haciendo es hacer una especie de hipervinculo para el documento PDF, esto -
                 * se logra gracias a que el ACTION_VIEW le dice al intent que tiene que mostrar el contenido, -
                 * luego con el setDataAndType lo que estamos haciendo es indicar que contenido queremos mostrar -
                 * y que tipo de contenido es, que en este caso es un documento PDF, de ahi el porque se coloca: -
                 * application/pdf. Sin eso, prácticamente la aplicación (o incluso Android) no podrian saber que -
                 * tipo de contenido es para mostrarlo, de ahi el porque es importante.
                 *
                 * Para finalizar, también se añade un permiso adicional, el cual es: FLAG_GRANT_READ_URI_PERMISSION, -
                 * sin este permiso prácticamente no se podria ver el contenido (osea el URI), a pesar que ya tiene -
                 * los otros permisos para acceder al documento PDF respectivamente. */
                Intent visualizarDocumento = new Intent(Intent.ACTION_VIEW);
                visualizarDocumento.setDataAndType(uri, "application/pdf");
                visualizarDocumento.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                startActivity(visualizarDocumento);

            } else {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero en este momento no es posible descargar el reporte debido a que se selecciono más de un dato o que incluso no se selecciono ninguno.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }

        } catch (Exception error) {
            buscadorReportesTiempo.setVisibility(GONE);
            botonCrear.setVisibility(View.GONE);
            botonActualizar.setVisibility(View.GONE);
            botonEliminar.setVisibility(View.GONE);
            botonDescargar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontal.setVisibility(View.GONE);
            scrollHorizontalReportesPDF.setVisibility(View.GONE);

            logitoReportesTiempo.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoReportesTiempo.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible descargar el reporte en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }
}