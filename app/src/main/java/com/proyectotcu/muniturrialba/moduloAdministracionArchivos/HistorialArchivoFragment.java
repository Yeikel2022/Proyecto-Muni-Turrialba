package com.proyectotcu.muniturrialba.moduloAdministracionArchivos;

import static android.view.View.GONE;
import static android.view.View.TEXT_ALIGNMENT_VIEW_START;
import static android.view.View.VISIBLE;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Base64;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.SearchView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import com.proyectotcu.muniturrialba.R;
import com.proyectotcu.muniturrialba.manejoAPI.ConexionAPI;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.RegistroArchivoEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.RegistroArchivoInterface;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class HistorialArchivoFragment extends Fragment {

    //Variables globales para esta clase.
    TextView txtNombreArchivo, txtFormatoArchivo, txtFechaSubida, txtFechaEnvio, txtUsuarioOriginario, txtCorreoOriginario, txtDepartamentoOriginario, txtUsuarioDestinatario,
             txtCorreoDestinatario, txtDepartamentoDestinatario, txtEstadoArchivo, campoNombreArchivo, campoFormatoArchivo, campoFechaSubida, campoFechaEnvio, campoUsuarioOriginario,
             campoCorreoOriginario, campoDepartamentoOriginario, campoUsuarioDestinatario, campoCorreoDestinatario, campoDepartamentoDestinatario, campoEstadoArchivo, txtMensaje;
    Integer LargoContenido, AnchoContenido, TamañoLetraContenido, margenContenido, paddingTopContenido, paddingStartContenido, paddingEndContenido;

    TableRow tbrPrimeraFila, nuevaFila;
    HorizontalScrollView scrollHorizontal;

    TableRow.LayoutParams parametrosContenido;
    TableLayout tblTablaHistorialArchivos;
    ImageView logitoHistorialArchivos;
    SearchView buscadorHistorialArchivos;
    List<RegistroArchivoEntitie> datosOrdenados = new ArrayList<>();

    public static Boolean mensajeHistorialArchivo = false;
    public static Boolean historialPermitirTokenRefrescado = false;


    //Interfaz que contiene los métodos de la entidad archivo.
    RegistroArchivoInterface registroArchivoInterface;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view =  inflater.inflate(R.layout.fragment_historial_archivo, container, false);
        logitoHistorialArchivos = view.findViewById(R.id.img_fotoHistorialArchivos);
        buscadorHistorialArchivos = view.findViewById(R.id.sv_buscarHistorialArchivos);

        txtNombreArchivo = view.findViewById(R.id.txt_NombreArchivo_HistorialArchivos);
        txtFormatoArchivo = view.findViewById(R.id.txt_FormatoArchivo_HistorialArchivos);
        txtFechaSubida = view.findViewById(R.id.txt_FechaSubida_HistorialArchivos);
        txtFechaEnvio = view.findViewById(R.id.txt_InfoFechaEnvio_HistorialArchivos);
        txtUsuarioOriginario = view.findViewById(R.id.txt_UsuarioOriginario_HistorialArchivos);
        txtCorreoOriginario = view.findViewById(R.id.txt_CorreoOriginario_HistorialArchivos);
        txtDepartamentoOriginario = view.findViewById(R.id.txt_DepartamentoOriginario_HistorialArchivos);

        txtUsuarioDestinatario = view.findViewById(R.id.txt_UsuarioDestinatario_HistorialArchivos);
        txtCorreoDestinatario = view.findViewById(R.id.txt_CorreoDestinatario_HistorialArchivos);
        txtDepartamentoDestinatario = view.findViewById(R.id.txt_DepartamentoDestinatario_HistorialArchivos);
        txtEstadoArchivo = view.findViewById(R.id.txt_EstadoArchivo_HistorialArchivos);
        txtMensaje = view.findViewById(R.id.txt_MensajeHistorialArchivos);

        scrollHorizontal = view.findViewById(R.id.hsv_ScrollHorizontal_HistorialArchivos);
        tblTablaHistorialArchivos = view.findViewById(R.id.tbl_TablaContenido_HistorialArchivos);
        tbrPrimeraFila = view.findViewById(R.id.tbr_PrimeraFilaContenido_HistorialArchivos);

        logitoHistorialArchivos.setVisibility(GONE);
        txtMensaje.setVisibility(GONE);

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
            Boolean campoPermisoCrear = Boolean.parseBoolean(json.optString("permiso_Crear"));
            Boolean campoPermisoActualizar = Boolean.parseBoolean(json.optString("permiso_Actualizar"));
            Boolean campoPermisoEliminar = Boolean.parseBoolean(json.optString("permiso_Eliminar"));


            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                buscadorHistorialArchivos.setTooltipText("Sirve para buscar el nombre del archivo que se quiere visualizar. ");
            }

            buscadorHistorialArchivos.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextChange(String newText) {
                    return false;
                }

                @Override
                public boolean onQueryTextSubmit(String query) {
                    BuscarArchivos(tokenAccesoGuardado, tokenRefrescadoGuardado, datosOrdenados, query, campoCorreo);
                    buscadorHistorialArchivos.clearFocus();
                    return true;
                }
            });

            buscadorHistorialArchivos.setOnCloseListener(new SearchView.OnCloseListener() {
                @Override
                public boolean onClose() {
                    BuscarArchivos(tokenAccesoGuardado, tokenRefrescadoGuardado, datosOrdenados, "true", campoCorreo);
                    buscadorHistorialArchivos.clearFocus();
                    buscadorHistorialArchivos.setIconifiedByDefault(true);
                    return false;
                }
            });


            /* Aqui lo que se esta haciendo es validar si el usuario(a) tiene el rol: "Moderador", -
             * "Empleado" o "Administrador". */
            if (campoRol == 1 || campoRol == 2 || campoRol == 3) {
                Integer respuestaPermisos = ValidarPermisos(campoPermisoLeer, campoPermisoCrear, campoPermisoActualizar, campoPermisoEliminar);

                if (respuestaPermisos == 5) {
                    MostrarHistorialArchivos(tokenAccesoGuardado, tokenRefrescadoGuardado, null, false, campoCorreo);
                }
            }

        } catch (Exception error) {
            buscadorHistorialArchivos.setVisibility(GONE);
            scrollHorizontal.setVisibility(View.GONE);

            logitoHistorialArchivos.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoHistorialArchivos.setImageResource(R.drawable.icono_contenido_no_disponible);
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
            buscadorHistorialArchivos.setVisibility(GONE);
            scrollHorizontal.setVisibility(View.GONE);

            logitoHistorialArchivos.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoHistorialArchivos.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.AutorizacionDenegada));

            if(mensajeHistorialArchivo != true) {
                AlertDialog.Builder construirAlertaAutorizacion = new AlertDialog.Builder(getActivity());
                construirAlertaAutorizacion.setIcon(R.drawable.icono_error);
                construirAlertaAutorizacion.setMessage("Pero no tienes la autorización necesaria para realizar alguna acción dentro de este apartado.")
                        .setTitle("¡Lo sentimos!");

                construirAlertaAutorizacion.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajeHistorialArchivo = true;
                    }});

                AlertDialog ejecutarMensajeAutorizacion = construirAlertaAutorizacion.create();
                ejecutarMensajeAutorizacion.show();
            }

            return 0;
        }


        if(Leer == false) {
            buscadorHistorialArchivos.setVisibility(GONE);
            scrollHorizontal.setVisibility(View.GONE);

            logitoHistorialArchivos.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoHistorialArchivos.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.AutorizacionDenegada));

            if(mensajeHistorialArchivo != true) {
                AlertDialog.Builder construirAlertaAutorizacion = new AlertDialog.Builder(getActivity());
                construirAlertaAutorizacion.setIcon(R.drawable.icono_error);
                construirAlertaAutorizacion.setMessage("Pero no tienes la autorización necesaria para visualizar esta información.")
                        .setTitle("¡Lo sentimos!");

                construirAlertaAutorizacion.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajeHistorialArchivo = true;
                    }});

                AlertDialog ejecutarMensajeAutorizacion = construirAlertaAutorizacion.create();
                ejecutarMensajeAutorizacion.show();
            }

            return 0;
        }


        //El 5 se refiere a que el usuario(a) que inicio sesión si esta autorizado(a).
        return 5;
    }


    /* Metodo que sirve para buscar los registros de archivos dentro de la aplicación -
     * móvil respectivamente. */
    private void BuscarArchivos(String tokenAcceso, String tokenRefrescado, List<RegistroArchivoEntitie> listaDatos,
                                String textoIngresado, String correoOriginario) {
        try {
            List<RegistroArchivoEntitie> datosFiltrados = new ArrayList<>();

            if (textoIngresado.isEmpty() || textoIngresado.equals("true")) {
                datosFiltrados.addAll(listaDatos);
                MostrarHistorialArchivos(tokenAcceso, tokenRefrescado, datosFiltrados, false, correoOriginario);

            } else {
                for (RegistroArchivoEntitie registroArchivoEntitie : listaDatos) {
                    String nombreArchivo = registroArchivoEntitie.getNombreArchivo().toLowerCase().trim();

                    if (nombreArchivo.contains(textoIngresado.toLowerCase().trim())) {
                        datosFiltrados.add(registroArchivoEntitie);
                    }
                }

                if(datosFiltrados.isEmpty()) {
                    AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                    construirAlerta.setIcon(R.drawable.icono_advertencia);
                    construirAlerta.setMessage("Pero no se pudo encontrar el registro del archivo debido a que existen datos incorrectos o porque el registro no existe como tal. \n\nPor favor corriga los errores e intentelo de nuevo.")
                            .setTitle("¡Lo sentimos!");

                    construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {}});

                    AlertDialog ejecutarMensaje = construirAlerta.create();
                    ejecutarMensaje.show();

                    MostrarHistorialArchivos(tokenAcceso, tokenRefrescado, datosFiltrados, false, correoOriginario);

                } else {
                    MostrarHistorialArchivos(tokenAcceso, tokenRefrescado, datosFiltrados, true, correoOriginario);
                }
            }

        } catch (Exception error) {
            buscadorHistorialArchivos.setVisibility(GONE);
            scrollHorizontal.setVisibility(View.GONE);

            logitoHistorialArchivos.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoHistorialArchivos.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible visualizar la información del registro del archivo en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }


    /* Metodo que sirve para mostrar el historial de todos los registros de archivos -
     * dentro de la aplicación móvil respectivamente. */
    private void MostrarHistorialArchivos(String tokenAcceso, String tokenRefrescado, List<RegistroArchivoEntitie> listaActualizada,
                                          Boolean autorizacion, String correoOriginario) {

        /* Aqui lo que se valida es si el usuario(a) puede usar o no el token refrescado, de -
         * forma que asi se pueda tener un buen manejo en cuanto al uso de los tokens, ya que -
         * como tal el que se debe de usar en primera instancia es el token de acceso. */
        if(historialPermitirTokenRefrescado == false) {
            registroArchivoInterface = ConexionAPI.Conexion_API_Archivo(getActivity(), false);

        } else {
            registroArchivoInterface = ConexionAPI.Conexion_API_Archivo(getActivity(), true);
        }

        /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para obtener todos los -
         * registros de archivos desde el API. */
        Call<List<RegistroArchivoEntitie>> mostrarArchivos = registroArchivoInterface.obtenerArchivos(correoOriginario, tokenAcceso, tokenRefrescado);

        mostrarArchivos.enqueue(new Callback<List<RegistroArchivoEntitie>>() {
            @Override
            public void onResponse(Call<List<RegistroArchivoEntitie>> call, Response<List<RegistroArchivoEntitie>> response) {
                if (response.isSuccessful()) {
                    //Se resetean las variables:
                    Boolean mostrarInfoDefecto = false;
                    tblTablaHistorialArchivos.removeAllViews();
                    tbrPrimeraFila.setVisibility(GONE);

                    /* Aqui lo que se hace es ordenar los datos recibidos por medio -
                     * de la fecha de subida. */
                    datosOrdenados = response.body();
                    datosOrdenados.sort(new Comparator<RegistroArchivoEntitie>() {
                        @Override
                        public int compare(RegistroArchivoEntitie o1, RegistroArchivoEntitie o2) {
                            return o1.getFechaSubida().compareToIgnoreCase(o2.getFechaSubida());
                        }
                    });

                    /* Aqui lo que se esta haciendo es validar si el usuario(a) utilizo o no el botón de -
                     * búsqueda, de forma que muestre la información de aquello a lo que consulto. Pero, -
                     * si resulta que la autorización es un falso, entonces quiere decir que no busco nada, -
                     * por lo que se mostraria la información sin ningún tipo de cambio respectivo. */
                    if(autorizacion != false) {
                        tblTablaHistorialArchivos.removeAllViews();

                        for (int i = 0; i < listaActualizada.size(); i++) {
                            nuevaFila = new TableRow(getActivity());
                            nuevaFila.setBackground(getActivity().getDrawable(R.drawable.border_table));
                            campoNombreArchivo = new TextView(getActivity());
                            campoFormatoArchivo = new TextView(getActivity());
                            campoFechaSubida = new TextView(getActivity());
                            campoFechaEnvio = new TextView(getActivity());
                            campoUsuarioOriginario = new TextView(getActivity());
                            campoCorreoOriginario = new TextView(getActivity());
                            campoDepartamentoOriginario = new TextView(getActivity());
                            campoUsuarioDestinatario = new TextView(getActivity());
                            campoCorreoDestinatario = new TextView(getActivity());
                            campoDepartamentoDestinatario = new TextView(getActivity());
                            campoEstadoArchivo = new TextView(getActivity());
                            mostrarInfoDefecto = true;

                            LargoContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 390);
                            AnchoContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 205);
                            TamañoLetraContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_SP, 10);

                            parametrosContenido = new TableRow.LayoutParams(LargoContenido, AnchoContenido);
                            margenContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, -1);
                            parametrosContenido.setMarginStart(margenContenido);

                            paddingStartContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 11);
                            paddingEndContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 5);
                            paddingTopContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 5);

                            RegistroArchivoEntitie registroArchivo = listaActualizada.get(i);
                            String NombreArchivo  = registroArchivo.getNombreArchivo().trim();
                            String FormatoArchivo = registroArchivo.getFormatoArchivo();

                            String FechaSubida = registroArchivo.getFechaSubida().trim().replace("T", " ");
                            String FechaEnvio = registroArchivo.getFechaEnvio();

                            String UsuarioOriginario = registroArchivo.getNombreOriginario().trim() + " " + registroArchivo.getApellido_1_Originario().trim() + " " + registroArchivo.getApellido_2_Originario().trim();
                            String CorreoOriginario = registroArchivo.getCorreoElectronico_Originario().trim();
                            String DepartamentoOriginario = registroArchivo.getDepartamentoOriginario().trim();

                            String UsuarioDestinatario = registroArchivo.getNombreDestinatario().trim() + " " + registroArchivo.getApellido_1_Destinatario().trim() + " " + registroArchivo.getApellido_2_Destinatario().trim();
                            String CorreoDestinatario = registroArchivo.getCorreoElectronico_Destinatario().trim();
                            String DepartamentoDestinatario = registroArchivo.getDepartamentoDestinatario().trim();
                            String EstadoArchivo = registroArchivo.getEstadoArchivo().trim();

                            campoNombreArchivo.setText(NombreArchivo);
                            campoNombreArchivo.setWidth(LargoContenido);
                            campoNombreArchivo.setHeight(AnchoContenido);
                            campoNombreArchivo.setLayoutParams(parametrosContenido);
                            campoNombreArchivo.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoNombreArchivo.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoNombreArchivo.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoNombreArchivo.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoNombreArchivo.setTextColor(Color.BLACK);
                            campoNombreArchivo.setTextSize(TamañoLetraContenido);

                            campoFormatoArchivo.setText(FormatoArchivo);
                            campoFormatoArchivo.setWidth(LargoContenido);
                            campoFormatoArchivo.setHeight(AnchoContenido);
                            campoFormatoArchivo.setLayoutParams(parametrosContenido);
                            campoFormatoArchivo.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoFormatoArchivo.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoFormatoArchivo.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoFormatoArchivo.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoFormatoArchivo.setTextColor(Color.BLACK);
                            campoFormatoArchivo.setTextSize(TamañoLetraContenido);

                            campoFechaSubida.setText(FechaSubida);
                            campoFechaSubida.setWidth(LargoContenido);
                            campoFechaSubida.setHeight(AnchoContenido);
                            campoFechaSubida.setLayoutParams(parametrosContenido);
                            campoFechaSubida.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoFechaSubida.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoFechaSubida.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoFechaSubida.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoFechaSubida.setTextColor(Color.BLACK);
                            campoFechaSubida.setTextSize(TamañoLetraContenido);

                            if(FechaEnvio != null) {
                                txtFechaEnvio.setVisibility(VISIBLE);
                                campoFechaEnvio.setText(FechaEnvio.trim().replace("T", " "));

                            } else {
                                campoFechaEnvio.setText("No esta disponible por el momento.");
                            }
                            campoFechaEnvio.setWidth(LargoContenido);
                            campoFechaEnvio.setHeight(AnchoContenido);
                            campoFechaEnvio.setLayoutParams(parametrosContenido);
                            campoFechaEnvio.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoFechaEnvio.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoFechaEnvio.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoFechaEnvio.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoFechaEnvio.setTextColor(Color.BLACK);
                            campoFechaEnvio.setTextSize(TamañoLetraContenido);

                            campoUsuarioOriginario.setText(UsuarioOriginario);
                            campoUsuarioOriginario.setWidth(LargoContenido);
                            campoUsuarioOriginario.setHeight(AnchoContenido);
                            campoUsuarioOriginario.setLayoutParams(parametrosContenido);
                            campoUsuarioOriginario.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoUsuarioOriginario.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoUsuarioOriginario.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoUsuarioOriginario.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoUsuarioOriginario.setTextColor(Color.BLACK);
                            campoUsuarioOriginario.setTextSize(TamañoLetraContenido);

                            campoCorreoOriginario.setText(CorreoOriginario);
                            campoCorreoOriginario.setWidth(LargoContenido);
                            campoCorreoOriginario.setHeight(AnchoContenido);
                            campoCorreoOriginario.setLayoutParams(parametrosContenido);
                            campoCorreoOriginario.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoCorreoOriginario.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoCorreoOriginario.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoCorreoOriginario.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoCorreoOriginario.setTextColor(Color.BLACK);
                            campoCorreoOriginario.setTextSize(TamañoLetraContenido);

                            campoDepartamentoOriginario.setText(DepartamentoOriginario);
                            campoDepartamentoOriginario.setWidth(LargoContenido);
                            campoDepartamentoOriginario.setHeight(AnchoContenido);
                            campoDepartamentoOriginario.setLayoutParams(parametrosContenido);
                            campoDepartamentoOriginario.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoDepartamentoOriginario.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoDepartamentoOriginario.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoDepartamentoOriginario.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoDepartamentoOriginario.setTextColor(Color.BLACK);
                            campoDepartamentoOriginario.setTextSize(TamañoLetraContenido);

                            campoUsuarioDestinatario.setText(UsuarioDestinatario);
                            campoUsuarioDestinatario.setWidth(LargoContenido);
                            campoUsuarioDestinatario.setHeight(AnchoContenido);
                            campoUsuarioDestinatario.setLayoutParams(parametrosContenido);
                            campoUsuarioDestinatario.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoUsuarioDestinatario.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoUsuarioDestinatario.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoUsuarioDestinatario.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoUsuarioDestinatario.setTextColor(Color.BLACK);
                            campoUsuarioDestinatario.setTextSize(TamañoLetraContenido);

                            campoCorreoDestinatario.setText(CorreoDestinatario);
                            campoCorreoDestinatario.setWidth(LargoContenido);
                            campoCorreoDestinatario.setHeight(AnchoContenido);
                            campoCorreoDestinatario.setLayoutParams(parametrosContenido);
                            campoCorreoDestinatario.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoCorreoDestinatario.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoCorreoDestinatario.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoCorreoDestinatario.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoCorreoDestinatario.setTextColor(Color.BLACK);
                            campoCorreoDestinatario.setTextSize(TamañoLetraContenido);

                            campoDepartamentoDestinatario.setText(DepartamentoDestinatario);
                            campoDepartamentoDestinatario.setWidth(LargoContenido);
                            campoDepartamentoDestinatario.setHeight(AnchoContenido);
                            campoDepartamentoDestinatario.setLayoutParams(parametrosContenido);
                            campoDepartamentoDestinatario.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoDepartamentoDestinatario.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoDepartamentoDestinatario.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoDepartamentoDestinatario.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoDepartamentoDestinatario.setTextColor(Color.BLACK);
                            campoDepartamentoDestinatario.setTextSize(TamañoLetraContenido);

                            campoEstadoArchivo.setText(EstadoArchivo);
                            campoEstadoArchivo.setWidth(LargoContenido);
                            campoEstadoArchivo.setHeight(AnchoContenido);
                            campoEstadoArchivo.setLayoutParams(parametrosContenido);
                            campoEstadoArchivo.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoEstadoArchivo.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoEstadoArchivo.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoEstadoArchivo.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoEstadoArchivo.setTextColor(Color.BLACK);
                            campoEstadoArchivo.setTextSize(TamañoLetraContenido);

                            nuevaFila.addView(campoNombreArchivo);
                            nuevaFila.addView(campoFormatoArchivo);
                            nuevaFila.addView(campoFechaSubida);
                            nuevaFila.addView(campoFechaEnvio);
                            nuevaFila.addView(campoUsuarioOriginario);
                            nuevaFila.addView(campoCorreoOriginario);
                            nuevaFila.addView(campoDepartamentoOriginario);
                            nuevaFila.addView(campoUsuarioDestinatario);
                            nuevaFila.addView(campoCorreoDestinatario);
                            nuevaFila.addView(campoDepartamentoDestinatario);
                            nuevaFila.addView(campoEstadoArchivo);
                            tblTablaHistorialArchivos.addView(nuevaFila);
                        }

                        if (mostrarInfoDefecto != true) {
                            tbrPrimeraFila.setVisibility(VISIBLE);
                            tblTablaHistorialArchivos.addView(tbrPrimeraFila);
                        }

                    } else {
                        tblTablaHistorialArchivos.removeAllViews();

                        for (int i = 0; i < response.body().size(); i++) {
                            nuevaFila = new TableRow(getActivity());
                            nuevaFila.setBackground(getActivity().getDrawable(R.drawable.border_table));
                            campoNombreArchivo = new TextView(getActivity());
                            campoFormatoArchivo = new TextView(getActivity());
                            campoFechaSubida = new TextView(getActivity());
                            campoFechaEnvio = new TextView(getActivity());
                            campoUsuarioOriginario = new TextView(getActivity());
                            campoCorreoOriginario = new TextView(getActivity());
                            campoDepartamentoOriginario = new TextView(getActivity());
                            campoUsuarioDestinatario = new TextView(getActivity());
                            campoCorreoDestinatario = new TextView(getActivity());
                            campoDepartamentoDestinatario = new TextView(getActivity());
                            campoEstadoArchivo = new TextView(getActivity());
                            mostrarInfoDefecto = true;

                            LargoContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 390);
                            AnchoContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 205);
                            TamañoLetraContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_SP, 10);

                            parametrosContenido = new TableRow.LayoutParams(LargoContenido, AnchoContenido);
                            margenContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, -1);
                            parametrosContenido.setMarginStart(margenContenido);

                            paddingStartContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 11);
                            paddingEndContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 5);
                            paddingTopContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 5);

                            RegistroArchivoEntitie registroArchivo = datosOrdenados.get(i);
                            String NombreArchivo  = registroArchivo.getNombreArchivo().trim();
                            String FormatoArchivo = registroArchivo.getFormatoArchivo();

                            String FechaSubida = registroArchivo.getFechaSubida().trim().replace("T", " ");
                            String FechaEnvio = registroArchivo.getFechaEnvio();

                            String UsuarioOriginario = registroArchivo.getNombreOriginario().trim() + " " + registroArchivo.getApellido_1_Originario().trim() + " " + registroArchivo.getApellido_2_Originario().trim();
                            String CorreoOriginario = registroArchivo.getCorreoElectronico_Originario().trim();
                            String DepartamentoOriginario = registroArchivo.getDepartamentoOriginario().trim();

                            String UsuarioDestinatario = registroArchivo.getNombreDestinatario().trim() + " " + registroArchivo.getApellido_1_Destinatario().trim() + " " + registroArchivo.getApellido_2_Destinatario().trim();
                            String CorreoDestinatario = registroArchivo.getCorreoElectronico_Destinatario().trim();
                            String DepartamentoDestinatario = registroArchivo.getDepartamentoDestinatario().trim();
                            String EstadoArchivo = registroArchivo.getEstadoArchivo().trim();

                            campoNombreArchivo.setText(NombreArchivo);
                            campoNombreArchivo.setWidth(LargoContenido);
                            campoNombreArchivo.setHeight(AnchoContenido);
                            campoNombreArchivo.setLayoutParams(parametrosContenido);
                            campoNombreArchivo.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoNombreArchivo.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoNombreArchivo.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoNombreArchivo.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoNombreArchivo.setTextColor(Color.BLACK);
                            campoNombreArchivo.setTextSize(TamañoLetraContenido);

                            campoFormatoArchivo.setText(FormatoArchivo);
                            campoFormatoArchivo.setWidth(LargoContenido);
                            campoFormatoArchivo.setHeight(AnchoContenido);
                            campoFormatoArchivo.setLayoutParams(parametrosContenido);
                            campoFormatoArchivo.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoFormatoArchivo.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoFormatoArchivo.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoFormatoArchivo.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoFormatoArchivo.setTextColor(Color.BLACK);
                            campoFormatoArchivo.setTextSize(TamañoLetraContenido);

                            campoFechaSubida.setText(FechaSubida);
                            campoFechaSubida.setWidth(LargoContenido);
                            campoFechaSubida.setHeight(AnchoContenido);
                            campoFechaSubida.setLayoutParams(parametrosContenido);
                            campoFechaSubida.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoFechaSubida.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoFechaSubida.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoFechaSubida.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoFechaSubida.setTextColor(Color.BLACK);
                            campoFechaSubida.setTextSize(TamañoLetraContenido);

                            if(FechaEnvio != null) {
                                txtFechaEnvio.setVisibility(VISIBLE);
                                campoFechaEnvio.setText(FechaEnvio.trim().replace("T", " "));

                            } else {
                                campoFechaEnvio.setText("No esta disponible por el momento.");
                            }
                            campoFechaEnvio.setWidth(LargoContenido);
                            campoFechaEnvio.setHeight(AnchoContenido);
                            campoFechaEnvio.setLayoutParams(parametrosContenido);
                            campoFechaEnvio.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoFechaEnvio.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoFechaEnvio.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoFechaEnvio.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoFechaEnvio.setTextColor(Color.BLACK);
                            campoFechaEnvio.setTextSize(TamañoLetraContenido);

                            campoUsuarioOriginario.setText(UsuarioOriginario);
                            campoUsuarioOriginario.setWidth(LargoContenido);
                            campoUsuarioOriginario.setHeight(AnchoContenido);
                            campoUsuarioOriginario.setLayoutParams(parametrosContenido);
                            campoUsuarioOriginario.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoUsuarioOriginario.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoUsuarioOriginario.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoUsuarioOriginario.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoUsuarioOriginario.setTextColor(Color.BLACK);
                            campoUsuarioOriginario.setTextSize(TamañoLetraContenido);

                            campoCorreoOriginario.setText(CorreoOriginario);
                            campoCorreoOriginario.setWidth(LargoContenido);
                            campoCorreoOriginario.setHeight(AnchoContenido);
                            campoCorreoOriginario.setLayoutParams(parametrosContenido);
                            campoCorreoOriginario.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoCorreoOriginario.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoCorreoOriginario.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoCorreoOriginario.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoCorreoOriginario.setTextColor(Color.BLACK);
                            campoCorreoOriginario.setTextSize(TamañoLetraContenido);

                            campoDepartamentoOriginario.setText(DepartamentoOriginario);
                            campoDepartamentoOriginario.setWidth(LargoContenido);
                            campoDepartamentoOriginario.setHeight(AnchoContenido);
                            campoDepartamentoOriginario.setLayoutParams(parametrosContenido);
                            campoDepartamentoOriginario.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoDepartamentoOriginario.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoDepartamentoOriginario.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoDepartamentoOriginario.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoDepartamentoOriginario.setTextColor(Color.BLACK);
                            campoDepartamentoOriginario.setTextSize(TamañoLetraContenido);

                            campoUsuarioDestinatario.setText(UsuarioDestinatario);
                            campoUsuarioDestinatario.setWidth(LargoContenido);
                            campoUsuarioDestinatario.setHeight(AnchoContenido);
                            campoUsuarioDestinatario.setLayoutParams(parametrosContenido);
                            campoUsuarioDestinatario.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoUsuarioDestinatario.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoUsuarioDestinatario.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoUsuarioDestinatario.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoUsuarioDestinatario.setTextColor(Color.BLACK);
                            campoUsuarioDestinatario.setTextSize(TamañoLetraContenido);

                            campoCorreoDestinatario.setText(CorreoDestinatario);
                            campoCorreoDestinatario.setWidth(LargoContenido);
                            campoCorreoDestinatario.setHeight(AnchoContenido);
                            campoCorreoDestinatario.setLayoutParams(parametrosContenido);
                            campoCorreoDestinatario.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoCorreoDestinatario.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoCorreoDestinatario.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoCorreoDestinatario.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoCorreoDestinatario.setTextColor(Color.BLACK);
                            campoCorreoDestinatario.setTextSize(TamañoLetraContenido);

                            campoDepartamentoDestinatario.setText(DepartamentoDestinatario);
                            campoDepartamentoDestinatario.setWidth(LargoContenido);
                            campoDepartamentoDestinatario.setHeight(AnchoContenido);
                            campoDepartamentoDestinatario.setLayoutParams(parametrosContenido);
                            campoDepartamentoDestinatario.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoDepartamentoDestinatario.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoDepartamentoDestinatario.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoDepartamentoDestinatario.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoDepartamentoDestinatario.setTextColor(Color.BLACK);
                            campoDepartamentoDestinatario.setTextSize(TamañoLetraContenido);

                            campoEstadoArchivo.setText(EstadoArchivo);
                            campoEstadoArchivo.setWidth(LargoContenido);
                            campoEstadoArchivo.setHeight(AnchoContenido);
                            campoEstadoArchivo.setLayoutParams(parametrosContenido);
                            campoEstadoArchivo.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoEstadoArchivo.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoEstadoArchivo.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoEstadoArchivo.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoEstadoArchivo.setTextColor(Color.BLACK);
                            campoEstadoArchivo.setTextSize(TamañoLetraContenido);

                            nuevaFila.addView(campoNombreArchivo);
                            nuevaFila.addView(campoFormatoArchivo);
                            nuevaFila.addView(campoFechaSubida);
                            nuevaFila.addView(campoFechaEnvio);
                            nuevaFila.addView(campoUsuarioOriginario);
                            nuevaFila.addView(campoCorreoOriginario);
                            nuevaFila.addView(campoDepartamentoOriginario);
                            nuevaFila.addView(campoUsuarioDestinatario);
                            nuevaFila.addView(campoCorreoDestinatario);
                            nuevaFila.addView(campoDepartamentoDestinatario);
                            nuevaFila.addView(campoEstadoArchivo);
                            tblTablaHistorialArchivos.addView(nuevaFila);
                        }

                        if (mostrarInfoDefecto != true) {
                            tbrPrimeraFila.setVisibility(VISIBLE);
                            tblTablaHistorialArchivos.addView(tbrPrimeraFila);
                        }
                    }

                } else {
                    try {
                        /* Esto permite leer el error del Body, de modo -
                         * que sirva en el debug. */
                        String error = response.errorBody().string();
                        int errorRaw = response.raw().code();

                        if(errorRaw == 401) {
                            historialPermitirTokenRefrescado = true;
                            error = " Se finalizo la sesión de su cuenta.";
                        }

                        buscadorHistorialArchivos.setVisibility(GONE);
                        scrollHorizontal.setVisibility(View.GONE);

                        logitoHistorialArchivos.setVisibility(VISIBLE);
                        txtMensaje.setVisibility(VISIBLE);

                        logitoHistorialArchivos.setImageResource(R.drawable.icono_contenido_no_disponible);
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
                        buscadorHistorialArchivos.setVisibility(GONE);
                        scrollHorizontal.setVisibility(View.GONE);

                        logitoHistorialArchivos.setVisibility(VISIBLE);
                        txtMensaje.setVisibility(VISIBLE);

                        logitoHistorialArchivos.setImageResource(R.drawable.icono_contenido_no_disponible);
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
            public void onFailure(Call<List<RegistroArchivoEntitie>> call, Throwable t) {
                /* Sirve para ver en que fallo, el usuario(a) no lo debe ver:
                 * Toast.makeText(getActivity(), t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                buscadorHistorialArchivos.setVisibility(GONE);
                scrollHorizontal.setVisibility(View.GONE);

                logitoHistorialArchivos.setVisibility(VISIBLE);
                txtMensaje.setVisibility(VISIBLE);

                logitoHistorialArchivos.setImageResource(R.drawable.icono_contenido_no_disponible);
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
}