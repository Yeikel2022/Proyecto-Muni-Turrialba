package com.proyectotcu.muniturrialba.index;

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
import android.os.Build;
import android.os.Bundle;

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
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.FAQEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.FAQInterface;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class AyudaFragment extends Fragment {

    //Variables globales para esta clase.
    Integer LargoContenido, AnchoContenido, LargoCheckBox, AnchoCheckBox, TamañoLetraContenido, margenContenido,
            margenCheckBox, margenTop, paddingTopContenido, paddingStartContenido, paddingEndContenido;
    TextView txtPregunta, txtRespuesta, txtTipoPrioridad, campoPregunta, campoRespuesta, campoTipoPrioridad,
             txtMensaje;
    Button botonCrear, botonActualizar, botonEliminar;

    TableRow.LayoutParams parametrosContenido, parametrosCheckBox;
    HorizontalScrollView scrollHorizontal, scrollHorizontalBotones;
    CheckBox botonSeleccion, campoCheckBox;
    TableRow tbrPrimeraFila, nuevaFila;

    TableLayout tblTablaAyuda;
    ImageView logitoAyuda;
    SearchView buscadorAyuda;
    List<FAQEntitie> datosOrdenados;

    static Boolean mensajePermisosAyuda = false;
    protected static Boolean ayudaPermitirTokenRefrescado = false;


    //Interfaz que contiene los métodos de la entidad FAQ.
    FAQInterface faqInterface;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_ayuda, container, false);
        logitoAyuda = view.findViewById(R.id.img_fotoAyuda);
        buscadorAyuda = view.findViewById(R.id.sv_buscarTipoPrioridad);

        botonCrear = view.findViewById(R.id.btn_AñadirAyuda);
        botonActualizar = view.findViewById(R.id.btn_EditarAyuda);
        botonEliminar = view.findViewById(R.id.btn_EliminarAyuda);
        botonSeleccion = view.findViewById(R.id.btn_SeleccionDato);

        txtPregunta = view.findViewById(R.id.txt_Pregunta);
        txtRespuesta = view.findViewById(R.id.txt_Respuesta);
        txtTipoPrioridad = view.findViewById(R.id.txt_TipoPrioridad);
        txtMensaje = view.findViewById(R.id.txt_MensajeAyuda);

        scrollHorizontalBotones = view.findViewById(R.id.hsv_ScrollHorizontalBotones_Ayuda);
        scrollHorizontal = view.findViewById(R.id.hsv_ScrollHorizontal);
        tblTablaAyuda = view.findViewById(R.id.tbl_TablaAyuda);
        tbrPrimeraFila = view.findViewById(R.id.tbr_PrimeraFila);

        logitoAyuda.setVisibility(GONE);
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


            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                buscadorAyuda.setTooltipText("Sirve para buscar el tipo de prioridad que esta relacionada a una pregunta respectivamente. ");
            }

            buscadorAyuda.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextChange(String newText) {
                    return false;
                }

                @Override
                public boolean onQueryTextSubmit(String query) {
                    BuscarPrioridad(tokenAccesoGuardado, tokenRefrescadoGuardado, datosOrdenados, query);
                    buscadorAyuda.clearFocus();
                    return true;
                }
            });

            buscadorAyuda.setOnCloseListener(new SearchView.OnCloseListener() {
                @Override
                public boolean onClose() {
                    BuscarPrioridad(tokenAccesoGuardado, tokenRefrescadoGuardado, datosOrdenados, "true");
                    buscadorAyuda.clearFocus();
                    buscadorAyuda.setIconifiedByDefault(true);
                    return false;
                }
            });


            /* Aqui lo que se esta haciendo es validar si el usuario(a) tiene el rol: "Moderador" o -
             * "Administrador". */
            if (campoRol == 1 || campoRol == 2) {
                Integer respuestaPermisos = ValidarPermisos(campoPermisoLeer, campoPermisoCrear, campoPermisoActualizar, campoPermisoEliminar);

                if (respuestaPermisos == 5) {
                    botonCrear.setOnClickListener(v -> VistaCrearAyudaFAQ());
                    botonActualizar.setOnClickListener(v -> VistaActualizarAyudaFAQ());
                    botonEliminar.setOnClickListener(v -> {
                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                        construirAlerta.setIcon(R.drawable.icono_eliminar);
                        construirAlerta.setMessage("¿Esta completamente seguro(a) de eliminar esta pregunta de forma permanentemente?")
                                .setTitle("Eliminar FAQ.");

                        construirAlerta.setPositiveButton("Si.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                EliminarAyudaFAQ(tokenAccesoGuardado, tokenRefrescadoGuardado);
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

                    MostrarAyudaFAQ(tokenAccesoGuardado, tokenRefrescadoGuardado, null, false);
                }
            }

            //Aqui lo que se esta haciendo es validar si el usuario(a) tiene el rol: "Empleado".
            if (campoRol == 3) {
                botonCrear.setVisibility(GONE);
                botonActualizar.setVisibility(GONE);
                botonEliminar.setVisibility(GONE);
                scrollHorizontalBotones.setVisibility(GONE);

                MostrarAyudaFAQ(tokenAccesoGuardado, tokenRefrescadoGuardado, null, false);
            }

        } catch (Exception error) {
            buscadorAyuda.setVisibility(View.GONE);
            botonCrear.setVisibility(View.GONE);
            botonActualizar.setVisibility(View.GONE);
            botonEliminar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontal.setVisibility(View.GONE);

            logitoAyuda.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoAyuda.setImageResource(R.drawable.icono_contenido_no_disponible);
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
        ArrayList<String> listaMensaje = new ArrayList<String>();
        String mensajeProveniente = "";

        if(Leer == false && Crear == false && Actualizar == false && Eliminar == false) {
            buscadorAyuda.setVisibility(View.GONE);
            botonCrear.setVisibility(View.GONE);
            botonActualizar.setVisibility(View.GONE);
            botonEliminar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontal.setVisibility(GONE);

            logitoAyuda.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoAyuda.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.AutorizacionDenegada));

            if(mensajePermisosAyuda != true) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero no tienes la autorización necesaria para realizar las acciones dentro del foro.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajePermisosAyuda = true;
                    }});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }

            return 0;
        }


        if(Crear == false) {
            botonCrear.setVisibility(GONE);
            listaMensaje.add("- Crear una nueva pregunta dentro del foro.\n\n");
        }


        if(Actualizar == false) {
            botonActualizar.setVisibility(GONE);
            listaMensaje.add("- Actualizar una pregunta que está situada en el foro.\n\n");
        }


        if(Eliminar == false) {
            botonEliminar.setVisibility(GONE);
            listaMensaje.add("- Eliminar una pregunta que está situada en el foro.\n\n");
        }


        if(Crear != true || Actualizar != true || Eliminar != true) {
            if(listaMensaje.size() == 3) {
                scrollHorizontalBotones.setVisibility(GONE);
            }

            if(mensajePermisosAyuda != true) {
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
                        mensajePermisosAyuda = true;
                    }
                });

                AlertDialog ejecutarMensajeCrear = construirAlertaCrear.create();
                ejecutarMensajeCrear.show();
            }
        }

        //El 5 se refiere a que el usuario(a) que inicio sesión si esta autorizado(a).
        return 5;
    }


    /* Metodo que sirve para buscar las preguntas y respuestas dentro de la aplicación -
     * móvil respectivamente. */
    private void BuscarPrioridad(String tokenAcceso, String tokenRefrescado, List<FAQEntitie> listaDatos,
                                 String textoIngresado) {
        try {
            List<FAQEntitie> datosFiltrados = new ArrayList<>();

            if(textoIngresado.isEmpty() || textoIngresado.equals("true")){
                datosFiltrados.addAll(listaDatos);
                MostrarAyudaFAQ(tokenAcceso, tokenRefrescado, datosFiltrados, false);

            } else {
                for(FAQEntitie faqEntitie : listaDatos) {
                    String tipoPrioridad = faqEntitie.getTipoPrioridad().toLowerCase().trim();

                    if(tipoPrioridad.contains(textoIngresado.toLowerCase().trim())) {
                        datosFiltrados.add(faqEntitie);
                    }
                }

                if(datosFiltrados.isEmpty()) {
                    AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                    construirAlerta.setIcon(R.drawable.icono_advertencia);
                    construirAlerta.setMessage("Pero no se pudo encontrar la pregunta debido a que existen datos incorrectos o porque el registro no existe como tal." + "\n\nPor favor, corriga los errores e intentelo de nuevo.")
                            .setTitle("¡Lo sentimos!");

                    construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {}});

                    AlertDialog ejecutarMensaje = construirAlerta.create();
                    ejecutarMensaje.show();

                    MostrarAyudaFAQ(tokenAcceso, tokenRefrescado, datosFiltrados, false);

                } else {
                    MostrarAyudaFAQ(tokenAcceso, tokenRefrescado, datosFiltrados, true);
                }
            }

        } catch (Exception error) {
            buscadorAyuda.setVisibility(View.GONE);
            botonCrear.setVisibility(View.GONE);
            botonActualizar.setVisibility(View.GONE);
            botonEliminar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontal.setVisibility(View.GONE);

            logitoAyuda.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoAyuda.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible visualizar la información en estos momentos debido a un problema técnico. Por favor intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }


    /* Metodo que sirve para mostrar todas las preguntas y respuestas -
     * dentro de la aplicación móvil respectivamente. */
    private void MostrarAyudaFAQ(String tokenAcceso, String tokenRefrescado, List<FAQEntitie> listaActualizada,
                                 Boolean autorizacion) {

        /* Aqui lo que se valida es si el usuario(a) puede usar o no el token refrescado, de -
         * forma que asi se pueda tener un buen manejo en cuanto al uso de los tokens, ya que -
         * como tal el que se debe de usar en primera instancia es el token de acceso. */
        if(ayudaPermitirTokenRefrescado == false) {
            faqInterface = ConexionAPI.Conexion_API_FAQ(getActivity(), false);

        } else {
            faqInterface = ConexionAPI.Conexion_API_FAQ(getActivity(), true);
        }

        /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para obtener todas las -
         * preguntas y respuestas desde el API. */
        Call<List<FAQEntitie>> mostrarFAQs = faqInterface.obtenerFAQs(tokenAcceso, tokenRefrescado);

        mostrarFAQs.enqueue(new Callback<List<FAQEntitie>>() {
            @Override
            public void onResponse(Call<List<FAQEntitie>> call, Response<List<FAQEntitie>> response) {
                if (response.isSuccessful()) {
                    //Se resetean las variables:
                    Boolean mostrarInfoDefecto = false;
                    tblTablaAyuda.removeAllViews();
                    tbrPrimeraFila.setVisibility(GONE);
                    botonSeleccion.setVisibility(GONE);

                    /* Aqui lo que se hace es ordenar los datos recibidos por medio -
                     * de la pregunta. */
                    datosOrdenados = response.body();
                    datosOrdenados.sort(new Comparator<FAQEntitie>() {
                        @Override
                        public int compare(FAQEntitie o1, FAQEntitie o2) {
                            return o1.getPregunta().compareToIgnoreCase(o2.getPregunta());
                        }
                    });

                    /* Aqui lo que se esta haciendo es validar si el usuario(a) utilizo o no el botón de -
                     * búsqueda, de forma que muestre la información de aquello a lo que consulto. Pero, -
                     * si resulta que la autorización es un falso, entonces quiere decir que no busco nada, -
                     * por lo que se mostraria la información sin ningún tipo de cambio respectivo. */
                    if(autorizacion != false) {
                        tblTablaAyuda.removeAllViews();

                        for (int i = 0; i < listaActualizada.size(); i++) {
                            nuevaFila = new TableRow(getActivity());
                            nuevaFila.setBackground(getActivity().getDrawable(R.drawable.border_table));
                            campoCheckBox = new CheckBox(getActivity());
                            campoPregunta = new TextView(getActivity());
                            campoRespuesta = new TextView(getActivity());
                            campoTipoPrioridad = new TextView(getActivity());
                            mostrarInfoDefecto = true;

                            LargoContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 350);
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

                            FAQEntitie faqEntitie = listaActualizada.get(i);
                            String Pregunta = faqEntitie.getPregunta().trim();
                            String Respuesta = faqEntitie.getRespuesta().trim();
                            String Tipo_Prioridad = faqEntitie.getTipoPrioridad().trim();

                            campoCheckBox.setWidth(LargoCheckBox);
                            campoCheckBox.setHeight(AnchoCheckBox);
                            campoCheckBox.setLayoutParams(parametrosCheckBox);
                            campoCheckBox.setTop(margenTop);
                            campoCheckBox.setPaddingRelative(0, paddingTopContenido, 0, 0);
                            campoCheckBox.setButtonTintList(ColorStateList.valueOf(Color.BLACK));
                            campoCheckBox.setTag(faqEntitie);

                            campoPregunta.setText(Pregunta);
                            campoPregunta.setWidth(LargoContenido);
                            campoPregunta.setHeight(AnchoContenido);
                            campoPregunta.setLayoutParams(parametrosContenido);
                            campoPregunta.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoPregunta.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoPregunta.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoPregunta.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoPregunta.setTextColor(Color.BLACK);
                            campoPregunta.setTextSize(TamañoLetraContenido);

                            campoRespuesta.setText(Respuesta);
                            campoRespuesta.setWidth(LargoContenido);
                            campoRespuesta.setHeight(AnchoContenido);
                            campoRespuesta.setLayoutParams(parametrosContenido);
                            campoRespuesta.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoRespuesta.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoRespuesta.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoRespuesta.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoRespuesta.setTextColor(Color.BLACK);
                            campoRespuesta.setTextSize(TamañoLetraContenido);

                            campoTipoPrioridad.setText(Tipo_Prioridad);
                            campoTipoPrioridad.setWidth(LargoContenido);
                            campoTipoPrioridad.setHeight(AnchoContenido);
                            campoTipoPrioridad.setLayoutParams(parametrosContenido);
                            campoTipoPrioridad.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoTipoPrioridad.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoTipoPrioridad.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC);
                            campoTipoPrioridad.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoTipoPrioridad.setTextColor(Color.BLACK);
                            campoTipoPrioridad.setTextSize(TamañoLetraContenido);

                            nuevaFila.addView(campoCheckBox);
                            nuevaFila.addView(campoPregunta);
                            nuevaFila.addView(campoRespuesta);
                            nuevaFila.addView(campoTipoPrioridad);
                            tblTablaAyuda.addView(nuevaFila);
                        }

                        if (mostrarInfoDefecto != true) {
                            tbrPrimeraFila.setVisibility(VISIBLE);
                            tblTablaAyuda.addView(tbrPrimeraFila);
                            botonSeleccion.setVisibility(VISIBLE);
                        }

                    } else {
                        tblTablaAyuda.removeAllViews();

                        for (int i = 0; i < response.body().size(); i++) {
                            nuevaFila = new TableRow(getActivity());
                            nuevaFila.setBackground(getActivity().getDrawable(R.drawable.border_table));
                            campoCheckBox = new CheckBox(getActivity());
                            campoPregunta = new TextView(getActivity());
                            campoRespuesta = new TextView(getActivity());
                            campoTipoPrioridad = new TextView(getActivity());
                            mostrarInfoDefecto = true;

                            LargoContenido = ConvertirPropiedades(TypedValue.COMPLEX_UNIT_DIP, 350);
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

                            FAQEntitie faqEntitie = datosOrdenados.get(i);
                            String Pregunta = faqEntitie.getPregunta().trim();
                            String Respuesta = faqEntitie.getRespuesta().trim();
                            String Tipo_Prioridad = faqEntitie.getTipoPrioridad().trim();

                            campoCheckBox.setWidth(LargoCheckBox);
                            campoCheckBox.setHeight(AnchoCheckBox);
                            campoCheckBox.setLayoutParams(parametrosCheckBox);
                            campoCheckBox.setTop(margenTop);
                            campoCheckBox.setPaddingRelative(0, paddingTopContenido, 0, 0);
                            campoCheckBox.setButtonTintList(ColorStateList.valueOf(Color.BLACK));
                            campoCheckBox.setTag(faqEntitie);

                            campoPregunta.setText(Pregunta);
                            campoPregunta.setWidth(LargoContenido);
                            campoPregunta.setHeight(AnchoContenido);
                            campoPregunta.setLayoutParams(parametrosContenido);
                            campoPregunta.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoPregunta.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoPregunta.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoPregunta.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoPregunta.setTextColor(Color.BLACK);
                            campoPregunta.setTextSize(TamañoLetraContenido);

                            campoRespuesta.setText(Respuesta);
                            campoRespuesta.setWidth(LargoContenido);
                            campoRespuesta.setHeight(AnchoContenido);
                            campoRespuesta.setLayoutParams(parametrosContenido);
                            campoRespuesta.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoRespuesta.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoRespuesta.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                            campoRespuesta.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoRespuesta.setTextColor(Color.BLACK);
                            campoRespuesta.setTextSize(TamañoLetraContenido);

                            campoTipoPrioridad.setText(Tipo_Prioridad);
                            campoTipoPrioridad.setWidth(LargoContenido);
                            campoTipoPrioridad.setHeight(AnchoContenido);
                            campoTipoPrioridad.setLayoutParams(parametrosContenido);
                            campoTipoPrioridad.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                            campoTipoPrioridad.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                            campoTipoPrioridad.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC);
                            campoTipoPrioridad.setBackground(getActivity().getDrawable(R.drawable.border_table_row));
                            campoTipoPrioridad.setTextColor(Color.BLACK);
                            campoTipoPrioridad.setTextSize(TamañoLetraContenido);

                            nuevaFila.addView(campoCheckBox);
                            nuevaFila.addView(campoPregunta);
                            nuevaFila.addView(campoRespuesta);
                            nuevaFila.addView(campoTipoPrioridad);
                            tblTablaAyuda.addView(nuevaFila);
                        }

                        if (mostrarInfoDefecto != true) {
                            tbrPrimeraFila.setVisibility(VISIBLE);
                            tblTablaAyuda.addView(tbrPrimeraFila);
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
                            ayudaPermitirTokenRefrescado = true;
                            error = " Se finalizo la sesión de su cuenta.";
                        }

                        buscadorAyuda.setVisibility(View.GONE);
                        botonCrear.setVisibility(View.GONE);
                        botonActualizar.setVisibility(View.GONE);
                        botonEliminar.setVisibility(View.GONE);

                        scrollHorizontalBotones.setVisibility(View.GONE);
                        scrollHorizontal.setVisibility(View.GONE);

                        logitoAyuda.setVisibility(VISIBLE);
                        txtMensaje.setVisibility(VISIBLE);

                        logitoAyuda.setImageResource(R.drawable.icono_contenido_no_disponible);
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
                        buscadorAyuda.setVisibility(View.GONE);
                        botonCrear.setVisibility(View.GONE);
                        botonActualizar.setVisibility(View.GONE);
                        botonEliminar.setVisibility(View.GONE);

                        scrollHorizontalBotones.setVisibility(View.GONE);
                        scrollHorizontal.setVisibility(View.GONE);

                        logitoAyuda.setVisibility(VISIBLE);
                        txtMensaje.setVisibility(VISIBLE);

                        logitoAyuda.setImageResource(R.drawable.icono_contenido_no_disponible);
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
            public void onFailure(Call<List<FAQEntitie>> call, Throwable t) {
                /* Sirve para ver en que fallo, el usuario(a) no lo debe ver:
                 * Toast.makeText(getActivity(), t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                buscadorAyuda.setVisibility(View.GONE);
                botonCrear.setVisibility(View.GONE);
                botonActualizar.setVisibility(View.GONE);
                botonEliminar.setVisibility(View.GONE);

                scrollHorizontalBotones.setVisibility(View.GONE);
                scrollHorizontal.setVisibility(View.GONE);

                logitoAyuda.setVisibility(VISIBLE);
                txtMensaje.setVisibility(VISIBLE);

                logitoAyuda.setImageResource(R.drawable.icono_contenido_no_disponible);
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


    /* Metodo que sirve para llevar el usuario(a) hacia la vista de crear -
     * una pregunta y respuesta respectivamente. */
    private void VistaCrearAyudaFAQ() {
        Intent intentCrearAyuda = new Intent(getActivity(), AyudaCrearActivity.class);

        startActivity(intentCrearAyuda);

        getActivity().finish();
    }


    /* Metodo que sirve para llevar el usuario(a) hacia la vista de actualizar -
     * una pregunta y respuesta respectivamente. */
    private void VistaActualizarAyudaFAQ() {
        try {
            Integer cantidadChecks = 0;
            FAQEntitie datoSeleccionado = null;

            /* Aqui lo que esta haciendo es recorrer toda la tabla en donde están las preguntas -
             * y respuestas, para buscar aquel dato(s) que fueron seleccionados por el usuario(a). */
            for(int i = 0; i < tblTablaAyuda.getChildCount(); i++) {
                TableRow registroDatos = (TableRow) tblTablaAyuda.getChildAt(i);
                CheckBox seleccionDato = (CheckBox) registroDatos.getChildAt(0);


                if(seleccionDato.isChecked()) {
                    cantidadChecks++;
                    datoSeleccionado = (FAQEntitie) seleccionDato.getTag();
                }
            }

            //Aqui valida si realmente el usuario(a) selecciono una sola pregunta y respuesta.
            if(cantidadChecks == 1 && datoSeleccionado != null) {
                String preguntaGuardado = datoSeleccionado.getPregunta().trim();
                String respuestaGuardado = datoSeleccionado.getRespuesta().trim();
                String tipoPrioridadGuardado = datoSeleccionado.getTipoPrioridad().trim();


                Intent intentActualizarAyuda = new Intent(getActivity(), AyudaActualizarActivity.class);
                intentActualizarAyuda.putExtra("Pregunta", preguntaGuardado);
                intentActualizarAyuda.putExtra("Respuesta", respuestaGuardado);
                intentActualizarAyuda.putExtra("Tipo_Prioridad", tipoPrioridadGuardado);

                startActivity(intentActualizarAyuda);

                getActivity().finish();

            } else {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero en este momento no es posible actualizar la pregunta debido a que se selecciono más de un dato o que incluso no se selecciono ninguno.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }

        } catch (Exception error) {
            buscadorAyuda.setVisibility(View.GONE);
            botonCrear.setVisibility(View.GONE);
            botonActualizar.setVisibility(View.GONE);
            botonEliminar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontal.setVisibility(View.GONE);

            logitoAyuda.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoAyuda.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible actualizar la pregunta en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }


    /* Metodo que sirve para llevar el usuario(a) hacia la vista de eliminar -
     * una pregunta y respuesta respectivamente. */
    private void EliminarAyudaFAQ(String tokenAcceso, String tokenRefrescado) {
        try {
            Integer cantidadChecks = 0;
            FAQEntitie datoSeleccionado = null;

            for(int i = 0; i < tblTablaAyuda.getChildCount(); i++) {
                TableRow registroDatos = (TableRow) tblTablaAyuda.getChildAt(i);
                CheckBox seleccionDato = (CheckBox) registroDatos.getChildAt(0);


                if(seleccionDato.isChecked()) {
                    cantidadChecks++;
                    datoSeleccionado = (FAQEntitie) seleccionDato.getTag();
                }
            }


            if(cantidadChecks == 1 && datoSeleccionado != null) {
                String preguntaGuardado = datoSeleccionado.getPregunta().trim();

                if(ayudaPermitirTokenRefrescado == false) {
                    faqInterface = ConexionAPI.Conexion_API_FAQ(getActivity(), false);

                } else {
                    faqInterface = ConexionAPI.Conexion_API_FAQ(getActivity(), true);
                }

                Call<Boolean> eliminarFAQ = faqInterface.eliminarFAQ(preguntaGuardado, tokenAcceso, tokenRefrescado);

                eliminarFAQ.enqueue(new Callback<Boolean>() {
                    @Override
                    public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(getActivity(),
                                    "¡La pregunta seleccionada ha sido eliminada exitosamente!", Toast.LENGTH_SHORT).show();

                            MostrarAyudaFAQ(tokenAcceso, tokenRefrescado,  null, false);
                        } else {
                            try {
                                /* Esto permite leer el error del Body, de modo -
                                 * que sirva en el debug. */
                                String error = response.errorBody().string();
                                int errorRaw = response.raw().code();

                                if(errorRaw == 401) {
                                    ayudaPermitirTokenRefrescado = true;
                                    error = " Se finalizo la sesión de su cuenta.";
                                }

                                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                                construirAlerta.setIcon(R.drawable.icono_error);
                                construirAlerta.setMessage("Pero en este momento no es posible eliminar la pregunta debido a que:" + error.replace('"', ' ') + "\n\nPor favor, intentelo de nuevo.")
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
                                construirAlerta.setMessage("Pero no es posible eliminar la pregunta en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                        construirAlerta.setMessage("Pero no es posible eliminar la pregunta en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                                .setTitle("¡Lo sentimos!");

                        construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {}});

                        AlertDialog ejecutarMensaje = construirAlerta.create();
                        ejecutarMensaje.show();
                    }
                });

            } else {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero en este momento no es posible eliminar la pregunta debido a que se selecciono más de un dato o que incluso no se selecciono ninguno.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }

        } catch (Exception error) {
            buscadorAyuda.setVisibility(View.GONE);
            botonCrear.setVisibility(View.GONE);
            botonActualizar.setVisibility(View.GONE);
            botonEliminar.setVisibility(View.GONE);

            scrollHorizontalBotones.setVisibility(View.GONE);
            scrollHorizontal.setVisibility(View.GONE);

            logitoAyuda.setVisibility(VISIBLE);
            txtMensaje.setVisibility(VISIBLE);

            logitoAyuda.setImageResource(R.drawable.icono_contenido_no_disponible);
            txtMensaje.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(getActivity());
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible eliminar la pregunta en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }
}