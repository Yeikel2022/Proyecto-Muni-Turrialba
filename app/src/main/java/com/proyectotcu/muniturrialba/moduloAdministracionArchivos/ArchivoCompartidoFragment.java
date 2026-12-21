package com.proyectotcu.muniturrialba.moduloAdministracionArchivos;

import static android.view.View.GONE;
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
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.RegistroArchivoEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.RegistroArchivoInterface;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ArchivoCompartidoFragment extends Fragment {

    //Variables globales para esta clase.
    TextView txtArchivoCompartido, txtNombreArchivoCompartido, txtFormatoArchivoCompartido, txtUsuarioOriginarioCompartido, txtCorreoOriginarioCompartido, txtDepartamentoOriginarioCompartido,
             txtUsuarioDestinatarioCompartido, txtCorreoDestinatarioCompartido, txtDepartamentoDestinatarioCompartido, txtEstadoArchivoCompartido, campoArchivoCompartido, campoNombreArchivoCompartido,
             campoFormatoArchivoCompartido, campoUsuarioOriginarioCompartido, campoCorreoOriginarioCompartido, campoDepartamentoOriginarioCompartido, campoUsuarioDestinatarioCompartido,
             campoCorreoDestinatarioCompartido, campoDepartamentoDestinatarioCompartido, campoEstadoArchivoCompartido, txtMensaje;
    Integer LargoContenido, AnchoContenido, LargoCheckBox, AnchoCheckBox, TamañoLetraContenido, margenContenido, margenCheckBox, margenTop, paddingTopContenido, paddingStartContenido, paddingEndContenido;
    TableRow tbrPrimeraFilaCompartida, nuevaFilaCompartido;

    HorizontalScrollView scrollHorizontalCompartido, scrollHorizontalBotones;
    CheckBox botonSeleccionCompartido, campoCheckBoxCompartido;
    TableRow.LayoutParams parametrosCheckBox, parametrosContenido;

    Button botonDescargar;
    TableLayout tblTablaArchivosCompartido;
    ImageView logitoArchivosCompartidos;
    SearchView buscadorArchivosCompartidos;
    List<RegistroArchivoEntitie> datosOrdenados = new ArrayList<>();

    public static Boolean mensajeArchivosCompartidos = false;
    public static Boolean archivoCompartido_PermitirTokenRefrescado = false;


    //Interfaz que contiene los métodos de la entidad archivo.
    RegistroArchivoInterface registroArchivoInterface;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view =  inflater.inflate(R.layout.fragment_archivo_compartido, container, false);
        logitoArchivosCompartidos = view.findViewById(R.id.img_fotoArchivosCompartidos);
        buscadorArchivosCompartidos = view.findViewById(R.id.sv_buscarArchivosCompartidos);

        botonDescargar = view.findViewById(R.id.btn_Descargar_ArchivosCompartidos);
        botonSeleccionCompartido = view.findViewById(R.id.btn_SeleccionDato_ArchivosCompartidos);

        txtArchivoCompartido = view.findViewById(R.id.txt_Archivo_ArchivosCompartidos);
        txtNombreArchivoCompartido = view.findViewById(R.id.txt_NombreArchivo_ArchivosCompartidos);
        txtFormatoArchivoCompartido = view.findViewById(R.id.txt_FormatoArchivo_ArchivosCompartidos);

        txtUsuarioOriginarioCompartido = view.findViewById(R.id.txt_UsuarioOriginario_ArchivosCompartidos);
        txtCorreoOriginarioCompartido = view.findViewById(R.id.txt_CorreoOriginario_ArchivosCompartidos);
        txtDepartamentoOriginarioCompartido = view.findViewById(R.id.txt_DepartamentoOriginario_ArchivosCompartidos);
        txtUsuarioDestinatarioCompartido = view.findViewById(R.id.txt_UsuarioDestinatario_ArchivosCompartidos);
        txtCorreoDestinatarioCompartido = view.findViewById(R.id.txt_CorreoDestinatario_ArchivosCompartidos);
        txtDepartamentoDestinatarioCompartido = view.findViewById(R.id.txt_DepartamentoDestinatario_ArchivosCompartidos);

        txtEstadoArchivoCompartido = view.findViewById(R.id.txt_EstadoArchivo_ArchivosCompartidos);
        txtMensaje = view.findViewById(R.id.txt_MensajeArchivosCompartidos);

        scrollHorizontalCompartido = view.findViewById(R.id.hsv_ScrollHorizontal_ArchivosCompartidos);
        scrollHorizontalBotones = view.findViewById(R.id.hsv_ScrollHorizontalBotones_ArchivosCompartidos);

        tblTablaArchivosCompartido = view.findViewById(R.id.tbl_TablaContenido_ArchivosCompartidos);
        tbrPrimeraFilaCompartida = view.findViewById(R.id.tbr_PrimeraFilaContenido_ArchivosCompartidos);

        logitoArchivosCompartidos.setVisibility(GONE);
        txtMensaje.setVisibility(GONE);

        try {
            /* Aqui lo que se esta haciendo es obtener tanto el token de acceso como del token refrescado, esto -
             * porque se va a necesitar más adelante. Asimismo, el token de acceso se utilizaria para obtener -
             * toda la información que trae del usuario(a), como son: el correo electrónico, el rol y los -
             * permisos de autorización respectivamente. */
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
                buscadorArchivosCompartidos.setTooltipText("Sirve para buscar el nombre del archivo que se quiere seleccionar. ");
            }

            buscadorArchivosCompartidos.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextChange(String newText) {
                    return false;
                }

                @Override
                public boolean onQueryTextSubmit(String query) {
                    BuscarArchivos(tokenAccesoGuardado, tokenRefrescadoGuardado, datosOrdenados, query, campoCorreo);
                    buscadorArchivosCompartidos.clearFocus();
                    return true;
                }
            });

            buscadorArchivosCompartidos.setOnCloseListener(new SearchView.OnCloseListener() {
                @Override
                public boolean onClose() {
                    BuscarArchivos(tokenAccesoGuardado, tokenRefrescadoGuardado, datosOrdenados, "true", campoCorreo);
                    buscadorArchivosCompartidos.clearFocus();
                    buscadorArchivosCompartidos.setIconifiedByDefault(true);
                    return false;
                }
            });


            /* Aqui lo que se esta haciendo es validar si el usuario(a) tiene el rol: "Moderador", -
             * "Empleado" o "Administrador". */
            if (campoRol == 1 || campoRol == 2 || campoRol == 3) {
                Integer respuestaPermisos = ValidarPermisos(campoPermisoLeer, campoPermisoCrear, campoPermisoActualizar, campoPermisoEliminar);

                if (respuestaPermisos == 5) {
                    botonDescargar.setOnClickListener(v -> {
                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                        construirAlerta.setIcon(R.drawable.icono_descargar);
                        construirAlerta.setMessage("¿Esta completamente seguro(a) de descargar este registro de archivo de forma permanente?")
                                .setTitle("Descargar Registro de Archivo.");

                        construirAlerta.setPositiveButton("Si.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                DescargarRegistroArchivo();
                            }
                        });

                        construirAlerta.setNegativeButton("No.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Toast.makeText(getActivity(), "¡No se continuo con la descarga!", Toast.LENGTH_LONG).show();
                            }
                        });

                        AlertDialog ejecutarMensaje = construirAlerta.create();
                        ejecutarMensaje.show();
                    });

                    MostrarArchivosCompartidos(tokenAccesoGuardado, tokenRefrescadoGuardado, null, false, campoCorreo);
                }
            }

        } catch (Exception error) {
            buscadorArchivosCompartidos.setVisibility(GONE);
            botonDescargar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontalCompartido.setVisibility(View.GONE);

            logitoArchivosCompartidos.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoArchivosCompartidos.setImageResource(R.drawable.icono_contenido_no_disponible);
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
            buscadorArchivosCompartidos.setVisibility(GONE);
            botonDescargar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontalCompartido.setVisibility(View.GONE);

            logitoArchivosCompartidos.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoArchivosCompartidos.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.AutorizacionDenegada));

            if(mensajeArchivosCompartidos != true) {
                AlertDialog.Builder construirAlertaAutorizacion = new AlertDialog.Builder(getActivity());
                construirAlertaAutorizacion.setIcon(R.drawable.icono_error);
                construirAlertaAutorizacion.setMessage("Pero no tienes la autorización necesaria para realizar alguna acción dentro de este apartado.")
                        .setTitle("¡Lo sentimos!");

                construirAlertaAutorizacion.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajeArchivosCompartidos = true;
                    }});

                AlertDialog ejecutarMensajeAutorizacion = construirAlertaAutorizacion.create();
                ejecutarMensajeAutorizacion.show();
            }

            return 0;
        }


        if(Leer == false) {
            buscadorArchivosCompartidos.setVisibility(GONE);
            botonDescargar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontalCompartido.setVisibility(View.GONE);

            logitoArchivosCompartidos.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoArchivosCompartidos.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.AutorizacionDenegada));

            if(mensajeArchivosCompartidos != true) {
                AlertDialog.Builder construirAlertaAutorizacion = new AlertDialog.Builder(getActivity());
                construirAlertaAutorizacion.setIcon(R.drawable.icono_error);
                construirAlertaAutorizacion.setMessage("Pero no tienes la autorización necesaria para visualizar esta información.")
                        .setTitle("¡Lo sentimos!");

                construirAlertaAutorizacion.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajeArchivosCompartidos = true;
                    }});

                AlertDialog ejecutarMensajeAutorizacion = construirAlertaAutorizacion.create();
                ejecutarMensajeAutorizacion.show();
            }

            return 0;
        }


        //El 5 se refiere a que el usuario(a) que inicio sesión si esta autorizado(a).
        return 5;
    }


    /* Metodo que sirve para buscar los registros de archivos que fueron compartidos dentro -
     * de la aplicación móvil respectivamente. */
    private void BuscarArchivos(String tokenAcceso, String tokenRefrescado, List<RegistroArchivoEntitie> listaDatos,
                                String textoIngresado, String correo) {
        try {
            List<RegistroArchivoEntitie> datosFiltrados = new ArrayList<>();

            if (textoIngresado.isEmpty() || textoIngresado.equals("true")) {
                datosFiltrados.addAll(listaDatos);
                MostrarArchivosCompartidos(tokenAcceso, tokenRefrescado, datosFiltrados, false, correo);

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

                    MostrarArchivosCompartidos(tokenAcceso, tokenRefrescado, datosFiltrados, false, correo);

                } else {
                    MostrarArchivosCompartidos(tokenAcceso, tokenRefrescado, datosFiltrados, true, correo);
                }
            }

        } catch (Exception error) {
            buscadorArchivosCompartidos.setVisibility(GONE);
            botonDescargar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontalCompartido.setVisibility(View.GONE);

            logitoArchivosCompartidos.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoArchivosCompartidos.setImageResource(R.drawable.icono_contenido_no_disponible);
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


    /* Metodo que sirve para mostrar todos los registros de archivos que fueron compartidos -
     * dentro de la aplicación móvil respectivamente. */
    private void MostrarArchivosCompartidos(String tokenAcceso, String tokenRefrescado, List<RegistroArchivoEntitie> listaActualizada,
                                            Boolean autorizacion, String correo) {

        /* Aqui lo que se valida es si el usuario(a) puede usar o no el token refrescado, de -
         * forma que asi se pueda tener un buen manejo en cuanto al uso de los tokens, ya que -
         * como tal el que se debe de usar en primera instancia es el token de acceso. */
        if(archivoCompartido_PermitirTokenRefrescado == false) {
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
                    //Se resetean las variables:
                    Boolean mostrarInfoDefecto = false;
                    tblTablaArchivosCompartido.removeAllViews();
                    tbrPrimeraFilaCompartida.setVisibility(GONE);
                    botonSeleccionCompartido.setVisibility(GONE);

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
                        tblTablaArchivosCompartido.removeAllViews();

                        for (int i = 0; i < listaActualizada.size(); i++) {
                            nuevaFilaCompartido = new TableRow(getActivity());
                            nuevaFilaCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table));
                            campoCheckBoxCompartido = new CheckBox(getActivity());
                            campoArchivoCompartido = new TextView(getActivity());
                            campoNombreArchivoCompartido = new TextView(getActivity());
                            campoFormatoArchivoCompartido = new TextView(getActivity());
                            campoUsuarioOriginarioCompartido = new TextView(getActivity());
                            campoCorreoOriginarioCompartido = new TextView(getActivity());
                            campoDepartamentoOriginarioCompartido = new TextView(getActivity());
                            campoUsuarioDestinatarioCompartido = new TextView(getActivity());
                            campoCorreoDestinatarioCompartido = new TextView(getActivity());
                            campoDepartamentoDestinatarioCompartido = new TextView(getActivity());
                            campoEstadoArchivoCompartido = new TextView(getActivity());
                            mostrarInfoDefecto = true;

                            LargoContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 390);
                            AnchoContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 205);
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

                            RegistroArchivoEntitie registroArchivo = listaActualizada.get(i);
                            String Archivo = registroArchivo.getArchivo().trim();
                            String NombreArchivo = registroArchivo.getNombreArchivo().trim();
                            String FormatoArchivo = registroArchivo.getFormatoArchivo();

                            String UsuarioOriginario = registroArchivo.getNombreOriginario().trim() + " " + registroArchivo.getApellido_1_Originario().trim() + " " + registroArchivo.getApellido_2_Originario().trim();
                            String CorreoOriginario = registroArchivo.getCorreoElectronico_Originario().trim();
                            String DepartamentoOriginario = registroArchivo.getDepartamentoOriginario().trim();

                            String UsuarioDestinatario = registroArchivo.getNombreDestinatario().trim() + " " + registroArchivo.getApellido_1_Destinatario().trim() + " " + registroArchivo.getApellido_2_Destinatario().trim();
                            String CorreoDestinatario = registroArchivo.getCorreoElectronico_Destinatario().trim();
                            String DepartamentoDestinatario = registroArchivo.getDepartamentoDestinatario().trim();
                            String EstadoArchivo = registroArchivo.getEstadoArchivo().trim();

                            campoCheckBoxCompartido.setWidth(LargoCheckBox);
                            campoCheckBoxCompartido.setHeight(AnchoCheckBox);
                            campoCheckBoxCompartido.setLayoutParams(parametrosCheckBox);
                            campoCheckBoxCompartido.setTop(margenTop);
                            campoCheckBoxCompartido.setPaddingRelative(0, paddingTopContenido, 0, 0);
                            campoCheckBoxCompartido.setButtonTintList(ColorStateList.valueOf(Color.BLACK));
                            campoCheckBoxCompartido.setTag(registroArchivo);

                            campoArchivoCompartido.setText(Archivo);
                            campoArchivoCompartido.setWidth(LargoContenido);
                            campoArchivoCompartido.setHeight(AnchoContenido);
                            campoArchivoCompartido.setLayoutParams(parametrosContenido);
                            campoArchivoCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoArchivoCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoArchivoCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoArchivoCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoArchivoCompartido.setTextColor(Color.BLACK);
                            campoArchivoCompartido.setTextSize(TamañoLetraContenido);

                            campoNombreArchivoCompartido.setText(NombreArchivo);
                            campoNombreArchivoCompartido.setWidth(LargoContenido);
                            campoNombreArchivoCompartido.setHeight(AnchoContenido);
                            campoNombreArchivoCompartido.setLayoutParams(parametrosContenido);
                            campoNombreArchivoCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoNombreArchivoCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoNombreArchivoCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoNombreArchivoCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoNombreArchivoCompartido.setTextColor(Color.BLACK);
                            campoNombreArchivoCompartido.setTextSize(TamañoLetraContenido);

                            campoFormatoArchivoCompartido.setText(FormatoArchivo);
                            campoFormatoArchivoCompartido.setWidth(LargoContenido);
                            campoFormatoArchivoCompartido.setHeight(AnchoContenido);
                            campoFormatoArchivoCompartido.setLayoutParams(parametrosContenido);
                            campoFormatoArchivoCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoFormatoArchivoCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoFormatoArchivoCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoFormatoArchivoCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoFormatoArchivoCompartido.setTextColor(Color.BLACK);
                            campoFormatoArchivoCompartido.setTextSize(TamañoLetraContenido);

                            campoUsuarioOriginarioCompartido.setText(UsuarioOriginario);
                            campoUsuarioOriginarioCompartido.setWidth(LargoContenido);
                            campoUsuarioOriginarioCompartido.setHeight(AnchoContenido);
                            campoUsuarioOriginarioCompartido.setLayoutParams(parametrosContenido);
                            campoUsuarioOriginarioCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoUsuarioOriginarioCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoUsuarioOriginarioCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoUsuarioOriginarioCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoUsuarioOriginarioCompartido.setTextColor(Color.BLACK);
                            campoUsuarioOriginarioCompartido.setTextSize(TamañoLetraContenido);

                            campoCorreoOriginarioCompartido.setText(CorreoOriginario);
                            campoCorreoOriginarioCompartido.setWidth(LargoContenido);
                            campoCorreoOriginarioCompartido.setHeight(AnchoContenido);
                            campoCorreoOriginarioCompartido.setLayoutParams(parametrosContenido);
                            campoCorreoOriginarioCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoCorreoOriginarioCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoCorreoOriginarioCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoCorreoOriginarioCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoCorreoOriginarioCompartido.setTextColor(Color.BLACK);
                            campoCorreoOriginarioCompartido.setTextSize(TamañoLetraContenido);

                            campoDepartamentoOriginarioCompartido.setText(DepartamentoOriginario);
                            campoDepartamentoOriginarioCompartido.setWidth(LargoContenido);
                            campoDepartamentoOriginarioCompartido.setHeight(AnchoContenido);
                            campoDepartamentoOriginarioCompartido.setLayoutParams(parametrosContenido);
                            campoDepartamentoOriginarioCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoDepartamentoOriginarioCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoDepartamentoOriginarioCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoDepartamentoOriginarioCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoDepartamentoOriginarioCompartido.setTextColor(Color.BLACK);
                            campoDepartamentoOriginarioCompartido.setTextSize(TamañoLetraContenido);

                            campoUsuarioDestinatarioCompartido.setText(UsuarioDestinatario);
                            campoUsuarioDestinatarioCompartido.setWidth(LargoContenido);
                            campoUsuarioDestinatarioCompartido.setHeight(AnchoContenido);
                            campoUsuarioDestinatarioCompartido.setLayoutParams(parametrosContenido);
                            campoUsuarioDestinatarioCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoUsuarioDestinatarioCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoUsuarioDestinatarioCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoUsuarioDestinatarioCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoUsuarioDestinatarioCompartido.setTextColor(Color.BLACK);
                            campoUsuarioDestinatarioCompartido.setTextSize(TamañoLetraContenido);

                            campoCorreoDestinatarioCompartido.setText(CorreoDestinatario);
                            campoCorreoDestinatarioCompartido.setWidth(LargoContenido);
                            campoCorreoDestinatarioCompartido.setHeight(AnchoContenido);
                            campoCorreoDestinatarioCompartido.setLayoutParams(parametrosContenido);
                            campoCorreoDestinatarioCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoCorreoDestinatarioCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoCorreoDestinatarioCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoCorreoDestinatarioCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoCorreoDestinatarioCompartido.setTextColor(Color.BLACK);
                            campoCorreoDestinatarioCompartido.setTextSize(TamañoLetraContenido);

                            campoDepartamentoDestinatarioCompartido.setText(DepartamentoDestinatario);
                            campoDepartamentoDestinatarioCompartido.setWidth(LargoContenido);
                            campoDepartamentoDestinatarioCompartido.setHeight(AnchoContenido);
                            campoDepartamentoDestinatarioCompartido.setLayoutParams(parametrosContenido);
                            campoDepartamentoDestinatarioCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoDepartamentoDestinatarioCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoDepartamentoDestinatarioCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoDepartamentoDestinatarioCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoDepartamentoDestinatarioCompartido.setTextColor(Color.BLACK);
                            campoDepartamentoDestinatarioCompartido.setTextSize(TamañoLetraContenido);

                            campoEstadoArchivoCompartido.setText(EstadoArchivo);
                            campoEstadoArchivoCompartido.setWidth(LargoContenido);
                            campoEstadoArchivoCompartido.setHeight(AnchoContenido);
                            campoEstadoArchivoCompartido.setLayoutParams(parametrosContenido);
                            campoEstadoArchivoCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoEstadoArchivoCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoEstadoArchivoCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoEstadoArchivoCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoEstadoArchivoCompartido.setTextColor(Color.BLACK);
                            campoEstadoArchivoCompartido.setTextSize(TamañoLetraContenido);

                            nuevaFilaCompartido.addView(campoCheckBoxCompartido);
                            nuevaFilaCompartido.addView(campoArchivoCompartido);
                            nuevaFilaCompartido.addView(campoNombreArchivoCompartido);
                            nuevaFilaCompartido.addView(campoFormatoArchivoCompartido);
                            nuevaFilaCompartido.addView(campoUsuarioOriginarioCompartido);
                            nuevaFilaCompartido.addView(campoCorreoOriginarioCompartido);
                            nuevaFilaCompartido.addView(campoDepartamentoOriginarioCompartido);
                            nuevaFilaCompartido.addView(campoUsuarioDestinatarioCompartido);
                            nuevaFilaCompartido.addView(campoCorreoDestinatarioCompartido);
                            nuevaFilaCompartido.addView(campoDepartamentoDestinatarioCompartido);
                            nuevaFilaCompartido.addView(campoEstadoArchivoCompartido);
                            tblTablaArchivosCompartido.addView(nuevaFilaCompartido);
                        }

                        if (mostrarInfoDefecto != true) {
                            tbrPrimeraFilaCompartida.setVisibility(VISIBLE);
                            tblTablaArchivosCompartido.addView(tbrPrimeraFilaCompartida);
                            botonSeleccionCompartido.setVisibility(VISIBLE);
                        }

                    } else {
                        tblTablaArchivosCompartido.removeAllViews();

                        for (int i = 0; i < response.body().size(); i++) {
                            nuevaFilaCompartido = new TableRow(getActivity());
                            nuevaFilaCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table));
                            campoCheckBoxCompartido = new CheckBox(getActivity());
                            campoArchivoCompartido = new TextView(getActivity());
                            campoNombreArchivoCompartido = new TextView(getActivity());
                            campoFormatoArchivoCompartido = new TextView(getActivity());
                            campoUsuarioOriginarioCompartido = new TextView(getActivity());
                            campoCorreoOriginarioCompartido = new TextView(getActivity());
                            campoDepartamentoOriginarioCompartido = new TextView(getActivity());
                            campoUsuarioDestinatarioCompartido = new TextView(getActivity());
                            campoCorreoDestinatarioCompartido = new TextView(getActivity());
                            campoDepartamentoDestinatarioCompartido = new TextView(getActivity());
                            campoEstadoArchivoCompartido = new TextView(getActivity());
                            mostrarInfoDefecto = true;

                            LargoContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 390);
                            AnchoContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 205);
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

                            RegistroArchivoEntitie registroArchivo = datosOrdenados.get(i);
                            String Archivo = registroArchivo.getArchivo().trim();
                            String NombreArchivo = registroArchivo.getNombreArchivo().trim();
                            String FormatoArchivo = registroArchivo.getFormatoArchivo();

                            String UsuarioOriginario = registroArchivo.getNombreOriginario().trim() + " " + registroArchivo.getApellido_1_Originario().trim() + " " + registroArchivo.getApellido_2_Originario().trim();
                            String CorreoOriginario = registroArchivo.getCorreoElectronico_Originario().trim();
                            String DepartamentoOriginario = registroArchivo.getDepartamentoOriginario().trim();

                            String UsuarioDestinatario = registroArchivo.getNombreDestinatario().trim() + " " + registroArchivo.getApellido_1_Destinatario().trim() + " " + registroArchivo.getApellido_2_Destinatario().trim();
                            String CorreoDestinatario = registroArchivo.getCorreoElectronico_Destinatario().trim();
                            String DepartamentoDestinatario = registroArchivo.getDepartamentoDestinatario().trim();
                            String EstadoArchivo = registroArchivo.getEstadoArchivo().trim();

                            campoCheckBoxCompartido.setWidth(LargoCheckBox);
                            campoCheckBoxCompartido.setHeight(AnchoCheckBox);
                            campoCheckBoxCompartido.setLayoutParams(parametrosCheckBox);
                            campoCheckBoxCompartido.setTop(margenTop);
                            campoCheckBoxCompartido.setPaddingRelative(0, paddingTopContenido, 0, 0);
                            campoCheckBoxCompartido.setButtonTintList(ColorStateList.valueOf(Color.BLACK));
                            campoCheckBoxCompartido.setTag(registroArchivo);

                            campoArchivoCompartido.setText(Archivo);
                            campoArchivoCompartido.setWidth(LargoContenido);
                            campoArchivoCompartido.setHeight(AnchoContenido);
                            campoArchivoCompartido.setLayoutParams(parametrosContenido);
                            campoArchivoCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoArchivoCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoArchivoCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoArchivoCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoArchivoCompartido.setTextColor(Color.BLACK);
                            campoArchivoCompartido.setTextSize(TamañoLetraContenido);

                            campoNombreArchivoCompartido.setText(NombreArchivo);
                            campoNombreArchivoCompartido.setWidth(LargoContenido);
                            campoNombreArchivoCompartido.setHeight(AnchoContenido);
                            campoNombreArchivoCompartido.setLayoutParams(parametrosContenido);
                            campoNombreArchivoCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoNombreArchivoCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoNombreArchivoCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoNombreArchivoCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoNombreArchivoCompartido.setTextColor(Color.BLACK);
                            campoNombreArchivoCompartido.setTextSize(TamañoLetraContenido);

                            campoFormatoArchivoCompartido.setText(FormatoArchivo);
                            campoFormatoArchivoCompartido.setWidth(LargoContenido);
                            campoFormatoArchivoCompartido.setHeight(AnchoContenido);
                            campoFormatoArchivoCompartido.setLayoutParams(parametrosContenido);
                            campoFormatoArchivoCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoFormatoArchivoCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoFormatoArchivoCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoFormatoArchivoCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoFormatoArchivoCompartido.setTextColor(Color.BLACK);
                            campoFormatoArchivoCompartido.setTextSize(TamañoLetraContenido);

                            campoUsuarioOriginarioCompartido.setText(UsuarioOriginario);
                            campoUsuarioOriginarioCompartido.setWidth(LargoContenido);
                            campoUsuarioOriginarioCompartido.setHeight(AnchoContenido);
                            campoUsuarioOriginarioCompartido.setLayoutParams(parametrosContenido);
                            campoUsuarioOriginarioCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoUsuarioOriginarioCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoUsuarioOriginarioCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoUsuarioOriginarioCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoUsuarioOriginarioCompartido.setTextColor(Color.BLACK);
                            campoUsuarioOriginarioCompartido.setTextSize(TamañoLetraContenido);

                            campoCorreoOriginarioCompartido.setText(CorreoOriginario);
                            campoCorreoOriginarioCompartido.setWidth(LargoContenido);
                            campoCorreoOriginarioCompartido.setHeight(AnchoContenido);
                            campoCorreoOriginarioCompartido.setLayoutParams(parametrosContenido);
                            campoCorreoOriginarioCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoCorreoOriginarioCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoCorreoOriginarioCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoCorreoOriginarioCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoCorreoOriginarioCompartido.setTextColor(Color.BLACK);
                            campoCorreoOriginarioCompartido.setTextSize(TamañoLetraContenido);

                            campoDepartamentoOriginarioCompartido.setText(DepartamentoOriginario);
                            campoDepartamentoOriginarioCompartido.setWidth(LargoContenido);
                            campoDepartamentoOriginarioCompartido.setHeight(AnchoContenido);
                            campoDepartamentoOriginarioCompartido.setLayoutParams(parametrosContenido);
                            campoDepartamentoOriginarioCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoDepartamentoOriginarioCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoDepartamentoOriginarioCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoDepartamentoOriginarioCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoDepartamentoOriginarioCompartido.setTextColor(Color.BLACK);
                            campoDepartamentoOriginarioCompartido.setTextSize(TamañoLetraContenido);

                            campoUsuarioDestinatarioCompartido.setText(UsuarioDestinatario);
                            campoUsuarioDestinatarioCompartido.setWidth(LargoContenido);
                            campoUsuarioDestinatarioCompartido.setHeight(AnchoContenido);
                            campoUsuarioDestinatarioCompartido.setLayoutParams(parametrosContenido);
                            campoUsuarioDestinatarioCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoUsuarioDestinatarioCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoUsuarioDestinatarioCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoUsuarioDestinatarioCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoUsuarioDestinatarioCompartido.setTextColor(Color.BLACK);
                            campoUsuarioDestinatarioCompartido.setTextSize(TamañoLetraContenido);

                            campoCorreoDestinatarioCompartido.setText(CorreoDestinatario);
                            campoCorreoDestinatarioCompartido.setWidth(LargoContenido);
                            campoCorreoDestinatarioCompartido.setHeight(AnchoContenido);
                            campoCorreoDestinatarioCompartido.setLayoutParams(parametrosContenido);
                            campoCorreoDestinatarioCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoCorreoDestinatarioCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoCorreoDestinatarioCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoCorreoDestinatarioCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoCorreoDestinatarioCompartido.setTextColor(Color.BLACK);
                            campoCorreoDestinatarioCompartido.setTextSize(TamañoLetraContenido);

                            campoDepartamentoDestinatarioCompartido.setText(DepartamentoDestinatario);
                            campoDepartamentoDestinatarioCompartido.setWidth(LargoContenido);
                            campoDepartamentoDestinatarioCompartido.setHeight(AnchoContenido);
                            campoDepartamentoDestinatarioCompartido.setLayoutParams(parametrosContenido);
                            campoDepartamentoDestinatarioCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoDepartamentoDestinatarioCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoDepartamentoDestinatarioCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoDepartamentoDestinatarioCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoDepartamentoDestinatarioCompartido.setTextColor(Color.BLACK);
                            campoDepartamentoDestinatarioCompartido.setTextSize(TamañoLetraContenido);

                            campoEstadoArchivoCompartido.setText(EstadoArchivo);
                            campoEstadoArchivoCompartido.setWidth(LargoContenido);
                            campoEstadoArchivoCompartido.setHeight(AnchoContenido);
                            campoEstadoArchivoCompartido.setLayoutParams(parametrosContenido);
                            campoEstadoArchivoCompartido.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoEstadoArchivoCompartido.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoEstadoArchivoCompartido.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoEstadoArchivoCompartido.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoEstadoArchivoCompartido.setTextColor(Color.BLACK);
                            campoEstadoArchivoCompartido.setTextSize(TamañoLetraContenido);

                            nuevaFilaCompartido.addView(campoCheckBoxCompartido);
                            nuevaFilaCompartido.addView(campoArchivoCompartido);
                            nuevaFilaCompartido.addView(campoNombreArchivoCompartido);
                            nuevaFilaCompartido.addView(campoFormatoArchivoCompartido);
                            nuevaFilaCompartido.addView(campoUsuarioOriginarioCompartido);
                            nuevaFilaCompartido.addView(campoCorreoOriginarioCompartido);
                            nuevaFilaCompartido.addView(campoDepartamentoOriginarioCompartido);
                            nuevaFilaCompartido.addView(campoUsuarioDestinatarioCompartido);
                            nuevaFilaCompartido.addView(campoCorreoDestinatarioCompartido);
                            nuevaFilaCompartido.addView(campoDepartamentoDestinatarioCompartido);
                            nuevaFilaCompartido.addView(campoEstadoArchivoCompartido);
                            tblTablaArchivosCompartido.addView(nuevaFilaCompartido);
                        }

                        if (mostrarInfoDefecto != true) {
                            tbrPrimeraFilaCompartida.setVisibility(VISIBLE);
                            tblTablaArchivosCompartido.addView(tbrPrimeraFilaCompartida);
                            botonSeleccionCompartido.setVisibility(VISIBLE);
                        }
                    }

                } else {
                    try {
                        /* Esto permite leer el error del Body, de modo -
                         * que sirva en el debug. */
                        String error = response.errorBody().string();
                        int errorRaw = response.raw().code();

                        if(errorRaw == 401) {
                            archivoCompartido_PermitirTokenRefrescado = true;
                            error = " Se finalizo la sesión de su cuenta.";
                        }

                        buscadorArchivosCompartidos.setVisibility(GONE);
                        botonDescargar.setVisibility(View.GONE);

                        scrollHorizontalBotones.setVisibility(View.GONE);
                        scrollHorizontalCompartido.setVisibility(View.GONE);

                        logitoArchivosCompartidos.setVisibility(VISIBLE);
                        txtMensaje.setVisibility(VISIBLE);

                        logitoArchivosCompartidos.setImageResource(R.drawable.icono_contenido_no_disponible);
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
                        buscadorArchivosCompartidos.setVisibility(GONE);
                        botonDescargar.setVisibility(View.GONE);

                        scrollHorizontalBotones.setVisibility(View.GONE);
                        scrollHorizontalCompartido.setVisibility(View.GONE);

                        logitoArchivosCompartidos.setVisibility(VISIBLE);
                        txtMensaje.setVisibility(VISIBLE);

                        logitoArchivosCompartidos.setImageResource(R.drawable.icono_contenido_no_disponible);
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
                buscadorArchivosCompartidos.setVisibility(GONE);
                botonDescargar.setVisibility(View.GONE);

                scrollHorizontalBotones.setVisibility(View.GONE);
                scrollHorizontalCompartido.setVisibility(View.GONE);

                logitoArchivosCompartidos.setVisibility(VISIBLE);
                txtMensaje.setVisibility(VISIBLE);

                logitoArchivosCompartidos.setImageResource(R.drawable.icono_contenido_no_disponible);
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


    /* Metodo que sirve para descargar el archivo compartido que selecciono el
     * usuario(a) respectivamente. */
    private void DescargarRegistroArchivo() {
        try {
            Integer cantidadChecks = 0;
            RegistroArchivoEntitie datoSeleccionado = null;

            /* Aqui lo que esta haciendo es recorrer toda la tabla en donde están los registros de -
             * archivos que fueron compartidos, para buscar aquel dato que fue seleccionado por el -
             * usuario(a). */
            for (int i = 0; i < tblTablaArchivosCompartido.getChildCount(); i++) {
                TableRow registroDatos = (TableRow) tblTablaArchivosCompartido.getChildAt(i);
                CheckBox seleccionDato = (CheckBox) registroDatos.getChildAt(0);


                if (seleccionDato.isChecked()) {
                    cantidadChecks++;
                    datoSeleccionado = (RegistroArchivoEntitie) seleccionDato.getTag();
                }
            }

            //Aqui valida si realmente el usuario(a) selecciono un solo registro de archivo.
            if (cantidadChecks == 1 && datoSeleccionado != null) {
                String archivoCompartido = datoSeleccionado.getArchivo().trim();
                String nombreArchivoCompartido = datoSeleccionado.getNombreArchivo().trim();
                String formatoArchivoCompartido = datoSeleccionado.getFormatoArchivo().trim().toLowerCase();

                /* Aqui lo que se esta haciendo es decodificar el archivo que selecciono el usuario(a), -
                 * de forma que se pueda obtener los bytes de ese mismo archivo respectivamente. */
                byte[] listaArchivo = Base64.decode(archivoCompartido, Base64.DEFAULT);

                /* Aqui lo que se esta haciendo es crear un archivo privado en la aplicación, pero dirigido al -
                 * almacenamiento externo. Además, se coloco un null en: getExternalFilesDir(), para que pueda -
                 * traer la raiz de los archivos que contiene la aplicación móvil. Además de colocarle el -
                 * nombre y el tipo de formato que tiene ese registro de archivo respectivamente. */
                File archivoPDF = new File(getActivity().getExternalFilesDir(null),
                        nombreArchivoCompartido + "." + formatoArchivoCompartido);

                /* Aqui lo que se esta haciendo es usar un FileOutputStream para poder leer el archivo que se -
                 * acaba de crear, de forma que, se pueda colocar toda la información sobre el documento PDF -
                 * de ese registro de archivo.
                 *
                 * Además, se coloco un: flush() para que todos los datos se fueran directamente al archivo -
                 * que se creo, de forma que asi se pueda evitar que los datos de ese documento PDF se pierdan -
                 * respectivamente. Ahora, también se coloco un close() para poder cerrar el lector y que no -
                 * quedara abierto. */
                FileOutputStream lectorArchivo = new FileOutputStream(archivoPDF);
                lectorArchivo.write(listaArchivo);
                lectorArchivo.flush();
                lectorArchivo.close();

                /* Aqui lo que se esta haciendo es obtener el URI que contiene la ruta del documento PDF de una -
                 * forma segura. Ahora, cabe aclarar que lo que se puso en el código: "getPackageName() + ".provider"" -
                 * es para poder construir la autoridad que fue definida en el manifest de una forma más dinamica, -
                 * evitando así que surja alguna inconsistencia a la hora de econtrarlo. Ya que dicha autoridad es -
                 * la que tiene el permiso de los file providers (además del XML con las rutas de los archivos), sin -
                 * eso prácticamente no se podria compartir el URI hacia otros archivos, pese que ya este dicho -
                 * URI en funcionamiento. */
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
                construirAlerta.setMessage("Pero en este momento no es posible descargar el archivo debido a que se selecciono más de un dato o que incluso no se selecciono ninguno.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }

        } catch (Exception error) {
            buscadorArchivosCompartidos.setVisibility(GONE);
            botonDescargar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontalCompartido.setVisibility(View.GONE);

            logitoArchivosCompartidos.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoArchivosCompartidos.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible descargar el archivo en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }
}