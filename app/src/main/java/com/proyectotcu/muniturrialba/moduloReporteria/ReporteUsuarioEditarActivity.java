package com.proyectotcu.muniturrialba.moduloReporteria;

import static android.view.View.GONE;
import static android.view.View.TEXT_ALIGNMENT_VIEW_START;
import static android.view.View.VISIBLE;

import static com.proyectotcu.muniturrialba.moduloReporteria.ReporteUsuarioFragment.documentosPDF;
import static com.proyectotcu.muniturrialba.moduloReporteria.ReporteUsuarioFragment.respaldoReporteUsuario;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.TypedValue;
import android.widget.CheckBox;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.proyectotcu.muniturrialba.R;
import com.proyectotcu.muniturrialba.databinding.ActivityReporteUsuariosEditarBinding;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.ExtensionInicioSesionEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.ExtensionReporteUsuarioEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.ReporteUsuarioEntitie;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Comparator;


public class ReporteUsuarioEditarActivity extends AppCompatActivity {

    //Variable para usar el ViewBinding de esta clase.
    private ActivityReporteUsuariosEditarBinding reporteUsuariosEditarBinding;

    //Variables globales:
    Integer LargoContenido, AnchoContenido, LargoCheckBox, AnchoCheckBox, TamañoLetraContenido, margenContenido, margenCheckBox,
            margenTop, paddingTopContenido, paddingStartContenido, paddingEndContenido;
    TextView campoNombreGuardado, campoApellidosGuardado, campoCedulaGuardado, campoCorreoGuardado, campoDepartamentoGuardado,
            campoRolGuardado, campoFechaCreacionGuardado, campoFechaInicioSesionGuardado, campoUltimaConexionGuardado;

    TableRow.LayoutParams parametrosContenido, parametrosCheckBox;
    String documentoRecorrido, idDocumentoRecorrido;

    TableRow filaGuardada;
    CheckBox campoCheckBoxGuardado;

    Gson gson = new Gson();
    ArrayList<ExtensionInicioSesionEntitie> datosOrdenados = new ArrayList<>();
    ArrayList<ExtensionInicioSesionEntitie> ListaDatosRecorrido = new ArrayList<>();
    ArrayList<ExtensionInicioSesionEntitie> Lista_Usuarios = new ArrayList<>();

    private static String listaTemporal, listaIdTemporal, listaDocumentoTemporal;
    protected static boolean Autorizacion = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        reporteUsuariosEditarBinding = ActivityReporteUsuariosEditarBinding.inflate(getLayoutInflater());
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(reporteUsuariosEditarBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_ReportesUsuarios_Editar), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        reporteUsuariosEditarBinding.imgFotoEditarReportesUsuarios.setVisibility(GONE);
        reporteUsuariosEditarBinding.txtMensajeEditarReportesUsuarios.setVisibility(GONE);

        try {
            //Sirve para que la aplicación siempre este en vertical:
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

            /* Aqui lo que se hace es obtener la lista de datos, el documento PDF y el id de ese documento PDF -
             * que fue seleccionado. */
            ListaDatosRecorrido = getIntent().getParcelableArrayListExtra("ListaDatos_DocumentoPDF_Seleccionado");
            documentoRecorrido = getIntent().getStringExtra("Documento_PDF_Seleccionado");
            idDocumentoRecorrido = getIntent().getStringExtra("idDocumento_PDF_Seleccionado");

            /* Si resulta que la tabla recorrida tiene un nulo como respuesta, eso quiere decir que, por parte de la clase: -
             * ReporteUsuarioInfoActivity, no se confirmo otro registro sobre los inicios de sesión. Por lo que entonces se -
             * colocaria en pantalla la lista original que el usuario(a) habia hecho previamente.
             *
             * NOTA: Esto se hace para evitar que en la siguiente validación la variable: ListaDatosRecorrido genere un error. */
            if(ListaDatosRecorrido == null) {
                Type listaParseada = new TypeToken<ArrayList<ExtensionInicioSesionEntitie>>(){}.getType();
                ArrayList<ExtensionInicioSesionEntitie> tablaOriginal = gson.fromJson(listaTemporal, listaParseada);

                datosOrdenados = tablaOriginal;

            } else {
                /* Aqui significa que si la variable: Autorizacion contiene un true como respuesta, entonces quiere decir que el -
                 * usuario(a) habia confirmado con añadir otro registro a la lista, y este mismo llego a la variable: ListaDatosRecorrido, -
                 * de forma que se realiza un parseo para obtener la lista previa y añadirla a esos nuevos datos, teniendo de esta -
                 * manera, la lista con los datos actualizados. */
                if(Autorizacion != false) {
                    Type listaParseada = new TypeToken<ArrayList<ExtensionInicioSesionEntitie>>(){}.getType();
                    ArrayList<ExtensionInicioSesionEntitie> tablaActualizada = gson.fromJson(listaTemporal, listaParseada);

                    for(int i = 0; i < tablaActualizada.size(); i++) {
                        ListaDatosRecorrido.add(tablaActualizada.get(i));
                    }
                }

                datosOrdenados = ListaDatosRecorrido;
            }


            /* Aqui lo que se esta haciendo es obtener el id y el documento PDF del reporte de usuario que el -
             * usuario(a) habia seleccionado. Esto se hace porque cuando el usuario(a) esta o no agregando -
             * nuevos datos a la lista, dicho id y documento desaparecen, de ahi el porque se hizo esta -
             * validación respectivamente. */
            if(idDocumentoRecorrido == null && documentoRecorrido == null) {
                Type listaParseada = new TypeToken<String>(){}.getType();
                idDocumentoRecorrido = gson.fromJson(listaIdTemporal, listaParseada);
                documentoRecorrido = gson.fromJson(listaDocumentoTemporal, listaParseada);
            }


            /* Aqui lo que se hace es ordenar los datos recibidos por medio -
             * del nombre y mostrar los datos. */
            datosOrdenados.sort(new Comparator<ExtensionInicioSesionEntitie>() {
                @Override
                public int compare(ExtensionInicioSesionEntitie o1, ExtensionInicioSesionEntitie o2) {
                    return o1.getNombre().compareToIgnoreCase(o2.getNombre());
                }
            });

            MostrarContenidoReporte();


            //Aqui se definen los botones de seleccionar un usuario(a), editar y eliminar respectivamente:
            reporteUsuariosEditarBinding.btnSeleccionarUsuarioEmpleadoEditarReportesUsuarios.setOnClickListener(v -> VistaOtroRegistro());
            reporteUsuariosEditarBinding.btnEditarReporteUsuario.setOnClickListener(v ->  {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ReporteUsuarioEditarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_actualizar);
                construirAlerta.setMessage("¿Esta completamente seguro(a) de actualizar este reporte respectivamente?")
                        .setTitle("Actualizar Reporte Usuario.");

                construirAlerta.setPositiveButton("Si.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ActualizarReporte();
                    }
                });

                construirAlerta.setNegativeButton("No.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Toast.makeText(ReporteUsuarioEditarActivity.this, "¡No se continuo con la actualización!", Toast.LENGTH_LONG).show();
                    }
                });

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            });

            reporteUsuariosEditarBinding.btnEliminarReporteUsuario.setOnClickListener(v -> {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ReporteUsuarioEditarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_eliminar);
                construirAlerta.setMessage("¿Esta completamente seguro(a) de eliminar estos datos del usuario(a) de forma permanente?")
                        .setTitle("Eliminar Datos Usuario(a).");

                construirAlerta.setPositiveButton("Si.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        EliminarReporte();
                    }
                });

                construirAlerta.setNegativeButton("No.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Toast.makeText(ReporteUsuarioEditarActivity.this, "¡No se continuo con la eliminación!", Toast.LENGTH_LONG).show();
                    }
                });

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            });

        } catch (Exception error) {
            reporteUsuariosEditarBinding.txtTituloEditarUsuarios.setVisibility(GONE);
            reporteUsuariosEditarBinding.hsvScrollHorizontalEditarReporteUsuario.setVisibility(GONE);
            reporteUsuariosEditarBinding.hsvScrollHorizontalBotonesEditarReporteUsuario.setVisibility(GONE);

            reporteUsuariosEditarBinding.btnSeleccionarUsuarioEmpleadoEditarReportesUsuarios.setVisibility(GONE);
            reporteUsuariosEditarBinding.btnEditarReporteUsuario.setVisibility(GONE);

            reporteUsuariosEditarBinding.imgFotoEditarReportesUsuarios.setVisibility(VISIBLE);
            reporteUsuariosEditarBinding.txtMensajeEditarReportesUsuarios.setVisibility(VISIBLE);

            reporteUsuariosEditarBinding.imgFotoEditarReportesUsuarios.setImageResource(R.drawable.icono_contenido_no_disponible);
            reporteUsuariosEditarBinding.txtMensajeEditarReportesUsuarios.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ReporteUsuarioEditarActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no fue posible finalizar el proceso en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }

        //Esto sirve para detectar cuando el usuario(a) quiera regresarse hacia atrás:
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                /* Se resetean estas variables para evitar posibles enredos, y también porque es -
                 * una buena práctica. */
                if(ListaDatosRecorrido != null) {
                    ListaDatosRecorrido.clear();
                }

                if(datosOrdenados != null) {
                    datosOrdenados.clear();
                }

                if(Lista_Usuarios != null) {
                    Lista_Usuarios.clear();
                }

                listaTemporal = null;
                listaIdTemporal = null;
                listaDocumentoTemporal = null;
                Autorizacion = false;

                Intent intentEditarReporte = new Intent(ReporteUsuarioEditarActivity.this, ReporteriaActivity.class);

                startActivity(intentEditarReporte);

                finish();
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


    /* Metodo que sirve para mostrar todos los inicios de sesión dentro de la aplicación -
     * móvil respectivamente. */
    private void MostrarContenidoReporte() {
        try {
            //Se resetean las variables:
            reporteUsuariosEditarBinding.tblTablaEditarReporteUsuario.removeAllViews();

            /* Aqui se valida si la lista tiene los inicios de sesión que el usuario(a) estuvo -
             * agregando, si no entonces simplemente mostrara el diseño que se coloco por defecto. */
            if(datosOrdenados.isEmpty()) {
                reporteUsuariosEditarBinding.tblTablaEditarReporteUsuario.addView(reporteUsuariosEditarBinding.tbrPrimeraFilaEditarReporteUsuario);
            }

            for (ExtensionInicioSesionEntitie extensionInicioSesionEntitie : datosOrdenados) {
                filaGuardada = new TableRow(ReporteUsuarioEditarActivity.this);
                filaGuardada.setBackground(ReporteUsuarioEditarActivity.this.getDrawable(R.drawable.border_table));
                campoCheckBoxGuardado = new CheckBox(ReporteUsuarioEditarActivity.this);
                campoNombreGuardado = new TextView(ReporteUsuarioEditarActivity.this);
                campoApellidosGuardado = new TextView(ReporteUsuarioEditarActivity.this);
                campoCedulaGuardado = new TextView(ReporteUsuarioEditarActivity.this);
                campoCorreoGuardado = new TextView(ReporteUsuarioEditarActivity.this);
                campoDepartamentoGuardado = new TextView(ReporteUsuarioEditarActivity.this);
                campoRolGuardado = new TextView(ReporteUsuarioEditarActivity.this);
                campoFechaCreacionGuardado = new TextView(ReporteUsuarioEditarActivity.this);
                campoFechaInicioSesionGuardado = new TextView(ReporteUsuarioEditarActivity.this);
                campoUltimaConexionGuardado = new TextView(ReporteUsuarioEditarActivity.this);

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

                String Nombre = extensionInicioSesionEntitie.getNombre().trim();
                String Apellidos = extensionInicioSesionEntitie.getApellido_1().trim() + " " + extensionInicioSesionEntitie.getApellido_2().trim();
                String Cedula = extensionInicioSesionEntitie.getCedula().toString().trim();
                String Correo = extensionInicioSesionEntitie.getCorreo_Electronico().trim();
                String Departamento = extensionInicioSesionEntitie.getDepartamento().trim();
                String NombreRol = extensionInicioSesionEntitie.getNombre_Rol().trim();
                String FechaCreacion = extensionInicioSesionEntitie.getFecha_Creacion().toString().trim().replace("T", " ");
                String FechaInicioSesion = extensionInicioSesionEntitie.getFecha_Inicio_Sesion().trim().substring(0, 10);
                String UltimaConexion = extensionInicioSesionEntitie.getUltima_Conexion().trim().replace("T", " ");

                campoCheckBoxGuardado.setChecked(true);
                campoCheckBoxGuardado.setWidth(LargoCheckBox);
                campoCheckBoxGuardado.setHeight(AnchoCheckBox);
                campoCheckBoxGuardado.setLayoutParams(parametrosCheckBox);
                campoCheckBoxGuardado.setTop(margenTop);
                campoCheckBoxGuardado.setPaddingRelative(0, paddingTopContenido, 0, 0);
                campoCheckBoxGuardado.setButtonTintList(ColorStateList.valueOf(Color.BLACK));
                campoCheckBoxGuardado.setTag(extensionInicioSesionEntitie);

                campoNombreGuardado.setText(Nombre);
                campoNombreGuardado.setWidth(LargoContenido);
                campoNombreGuardado.setHeight(AnchoContenido);
                campoNombreGuardado.setLayoutParams(parametrosContenido);
                campoNombreGuardado.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                campoNombreGuardado.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                campoNombreGuardado.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                campoNombreGuardado.setBackground(ReporteUsuarioEditarActivity.this.getDrawable(R.drawable.border_table_row));
                campoNombreGuardado.setTextColor(Color.BLACK);
                campoNombreGuardado.setTextSize(TamañoLetraContenido);

                campoApellidosGuardado.setText(Apellidos);
                campoApellidosGuardado.setWidth(LargoContenido);
                campoApellidosGuardado.setHeight(AnchoContenido);
                campoApellidosGuardado.setLayoutParams(parametrosContenido);
                campoApellidosGuardado.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                campoApellidosGuardado.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                campoApellidosGuardado.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                campoApellidosGuardado.setBackground(ReporteUsuarioEditarActivity.this.getDrawable(R.drawable.border_table_row));
                campoApellidosGuardado.setTextColor(Color.BLACK);
                campoApellidosGuardado.setTextSize(TamañoLetraContenido);

                campoCedulaGuardado.setText(Cedula);
                campoCedulaGuardado.setWidth(LargoContenido);
                campoCedulaGuardado.setHeight(AnchoContenido);
                campoCedulaGuardado.setLayoutParams(parametrosContenido);
                campoCedulaGuardado.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                campoCedulaGuardado.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                campoCedulaGuardado.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                campoCedulaGuardado.setBackground(ReporteUsuarioEditarActivity.this.getDrawable(R.drawable.border_table_row));
                campoCedulaGuardado.setTextColor(Color.BLACK);
                campoCedulaGuardado.setTextSize(TamañoLetraContenido);

                campoCorreoGuardado.setText(Correo);
                campoCorreoGuardado.setWidth(LargoContenido);
                campoCorreoGuardado.setHeight(AnchoContenido);
                campoCorreoGuardado.setLayoutParams(parametrosContenido);
                campoCorreoGuardado.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                campoCorreoGuardado.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                campoCorreoGuardado.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                campoCorreoGuardado.setBackground(ReporteUsuarioEditarActivity.this.getDrawable(R.drawable.border_table_row));
                campoCorreoGuardado.setTextColor(Color.BLACK);
                campoCorreoGuardado.setTextSize(TamañoLetraContenido);

                campoDepartamentoGuardado.setText(Departamento);
                campoDepartamentoGuardado.setWidth(LargoContenido);
                campoDepartamentoGuardado.setHeight(AnchoContenido);
                campoDepartamentoGuardado.setLayoutParams(parametrosContenido);
                campoDepartamentoGuardado.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                campoDepartamentoGuardado.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                campoDepartamentoGuardado.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                campoDepartamentoGuardado.setBackground(ReporteUsuarioEditarActivity.this.getDrawable(R.drawable.border_table_row));
                campoDepartamentoGuardado.setTextColor(Color.BLACK);
                campoDepartamentoGuardado.setTextSize(TamañoLetraContenido);

                campoRolGuardado.setText(NombreRol);
                campoRolGuardado.setWidth(LargoContenido);
                campoRolGuardado.setHeight(AnchoContenido);
                campoRolGuardado.setLayoutParams(parametrosContenido);
                campoRolGuardado.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                campoRolGuardado.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                campoRolGuardado.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                campoRolGuardado.setBackground(ReporteUsuarioEditarActivity.this.getDrawable(R.drawable.border_table_row));
                campoRolGuardado.setTextColor(Color.BLACK);
                campoRolGuardado.setTextSize(TamañoLetraContenido);

                campoFechaCreacionGuardado.setText(FechaCreacion);
                campoFechaCreacionGuardado.setWidth(LargoContenido);
                campoFechaCreacionGuardado.setHeight(AnchoContenido);
                campoFechaCreacionGuardado.setLayoutParams(parametrosContenido);
                campoFechaCreacionGuardado.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                campoFechaCreacionGuardado.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                campoFechaCreacionGuardado.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                campoFechaCreacionGuardado.setBackground(ReporteUsuarioEditarActivity.this.getDrawable(R.drawable.border_table_row));
                campoFechaCreacionGuardado.setTextColor(Color.BLACK);
                campoFechaCreacionGuardado.setTextSize(TamañoLetraContenido);

                campoFechaInicioSesionGuardado.setText(FechaInicioSesion);
                campoFechaInicioSesionGuardado.setWidth(LargoContenido);
                campoFechaInicioSesionGuardado.setHeight(AnchoContenido);
                campoFechaInicioSesionGuardado.setLayoutParams(parametrosContenido);
                campoFechaInicioSesionGuardado.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                campoFechaInicioSesionGuardado.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                campoFechaInicioSesionGuardado.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                campoFechaInicioSesionGuardado.setBackground(ReporteUsuarioEditarActivity.this.getDrawable(R.drawable.border_table_row));
                campoFechaInicioSesionGuardado.setTextColor(Color.BLACK);
                campoFechaInicioSesionGuardado.setTextSize(TamañoLetraContenido);

                campoUltimaConexionGuardado.setText(UltimaConexion);
                campoUltimaConexionGuardado.setWidth(LargoContenido);
                campoUltimaConexionGuardado.setHeight(AnchoContenido);
                campoUltimaConexionGuardado.setLayoutParams(parametrosContenido);
                campoUltimaConexionGuardado.setPaddingRelative(paddingStartContenido, paddingTopContenido, paddingEndContenido, 0);
                campoUltimaConexionGuardado.setTextAlignment(TEXT_ALIGNMENT_VIEW_START);
                campoUltimaConexionGuardado.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                campoUltimaConexionGuardado.setBackground(ReporteUsuarioEditarActivity.this.getDrawable(R.drawable.border_table_row));
                campoUltimaConexionGuardado.setTextColor(Color.BLACK);
                campoUltimaConexionGuardado.setTextSize(TamañoLetraContenido);

                filaGuardada.addView(campoCheckBoxGuardado);
                filaGuardada.addView(campoNombreGuardado);
                filaGuardada.addView(campoApellidosGuardado);
                filaGuardada.addView(campoCedulaGuardado);
                filaGuardada.addView(campoCorreoGuardado);
                filaGuardada.addView(campoDepartamentoGuardado);
                filaGuardada.addView(campoRolGuardado);
                filaGuardada.addView(campoFechaCreacionGuardado);
                filaGuardada.addView(campoFechaInicioSesionGuardado);
                filaGuardada.addView(campoUltimaConexionGuardado);

                reporteUsuariosEditarBinding.tblTablaEditarReporteUsuario.addView(filaGuardada);
            }

        } catch (Exception error) {
            reporteUsuariosEditarBinding.txtTituloEditarUsuarios.setVisibility(GONE);
            reporteUsuariosEditarBinding.hsvScrollHorizontalEditarReporteUsuario.setVisibility(GONE);
            reporteUsuariosEditarBinding.hsvScrollHorizontalBotonesEditarReporteUsuario.setVisibility(GONE);

            reporteUsuariosEditarBinding.btnSeleccionarUsuarioEmpleadoEditarReportesUsuarios.setVisibility(GONE);
            reporteUsuariosEditarBinding.btnEditarReporteUsuario.setVisibility(GONE);

            reporteUsuariosEditarBinding.imgFotoEditarReportesUsuarios.setVisibility(VISIBLE);
            reporteUsuariosEditarBinding.txtMensajeEditarReportesUsuarios.setVisibility(VISIBLE);

            reporteUsuariosEditarBinding.imgFotoEditarReportesUsuarios.setImageResource(R.drawable.icono_contenido_no_disponible);
            reporteUsuariosEditarBinding.txtMensajeEditarReportesUsuarios.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ReporteUsuarioEditarActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no fue posible finalizar el proceso en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }


    /* Metodo que sirve para editar un reporte de usuario dentro de la aplicación -
     * móvil respectivamente. */
    private void ActualizarReporte() {
        try {
            ExtensionInicioSesionEntitie datoSeleccionado = null;

            /* Aqui lo que esta haciendo es recorrer toda la tabla en donde están los inicios de -
             * sesión para buscar aquellos datos que fueron seleccionados por el usuario(a). */
            for(int i = 0; i < reporteUsuariosEditarBinding.tblTablaEditarReporteUsuario.getChildCount(); i++) {
                TableRow registroDatos = (TableRow) reporteUsuariosEditarBinding.tblTablaEditarReporteUsuario.getChildAt(i);
                CheckBox seleccionDato = (CheckBox) registroDatos.getChildAt(0);


                if(seleccionDato.isChecked()) {
                    datoSeleccionado = (ExtensionInicioSesionEntitie) seleccionDato.getTag();
                    Lista_Usuarios.add(datoSeleccionado);
                }
            }


            /* Una vez que llega aqui, se empezara a configurar y crear un documento PDF con los datos seleccionados.
             * Eso si, dicho documento seria de forma temporal, esto porque el usuario(a) debe tener la opción de si -
             * querer descargar ese documento o no. */
            if(datoSeleccionado != null) {

                /* |=============================| Creación de variables: |=============================| */
                String Nombre = null;
                String Apellidos = null;
                String Cedula = null;
                String Correo = null;
                String Departamento = null;
                String Rol = null;
                String FechaCreacion = null;
                String FechaInicioSesion = null;
                String UltimaConexion = null;

                //Medidas que están relacionadas a las hojas (osea las páginas) del documento PDF.
                int largoPagina = 1315;
                int alturaPagina = 842;
                int numeroPagina = 1;

                //Medidas que están relacionadas a las celdas de las tablas que están en el documento PDF.
                int alturaCeldaFija = 100;
                int alturaCeldaActual = 185;
                int anchoCelda = 163;
                int columnas = 8;

                /* Medidas que están relacionadas a las posiciones que estarian las tablas y la información -
                 * dentro del documento PDF. */

                /* Esta medida está relacionada principalmente para saber si es necesario crear nuevas páginas en el -
                 * documento, esto por medio de una suma constante que involucra a las variables: "posicionY_Actual" -
                 * y "alturaCeldaActual", esto para poder determinar en una condición, si es necesario realizar otra -
                 * página para colocar la información restante. Además se utiliza también para que la tabla y su -
                 * información puedan estar en orden respectivamente.
                 *
                 * NOTA: Si bien se coloca esta suma: "posicionY_Actual += alturaCelda" después de cada for, esta -
                 * no serviria de nada sin esta validación: "posicionY_Actual + alturaCeldaActual > alturaPagina" -
                 * (y lo mismo seria al revés), por lo que esos dos códigos son importantes para que el metodo -
                 * pueda saber cuando es necesario crear una nueva hoja o no respectivamente. */
                int posicionY_Actual = 5;

                /* Esta medida está relacionada a la posición de la tabla, tal como la variable: "margenY_Superior", -
                 * solo que este se enfoca a la parte izquierda de la hoja al cual se va a situar la primera fila, -
                 * y de ahí las demás con la información respectiva.
                 *
                 * Además, a diferencia de la variable: "margenY_Superior", este es tomanda en cuenta en TODOS los -
                 * procesos para colocar y ordenar la información, tanto para los encabezados, como de los datos que -
                 * el usuario(a) haya seleccionado previamente. */
                int margenX_Izquierdo = 5;

                /* Esta medida está relacionada a la posición de la tabla, más especificamente, este sirve para la primera -
                 * fila de dicha tabla (osea los encabezados), sirviendo como un punto de partida para que la variable: -
                 * "posicionY_Actual", pueda tener una referencia para colocar ordenadamente la información. Además, se -
                 * coloco un 5 para que estuviera lo más cercano a la parte de arriba de la hoja al cual se va a situar. */
                int margenY_Superior = 5;

                ByteArrayOutputStream lectorArchivo = new ByteArrayOutputStream();
                PdfDocument reportePDF = new PdfDocument();


                /* |=============================| Creación de las páginas del documento PDF: |=============================| */

                //Configuración de la primera página:
                PdfDocument.PageInfo configuracionPaginaIntroductoria = new PdfDocument.PageInfo.Builder(largoPagina, alturaPagina, 1).create();
                PdfDocument.Page paginaIntroductoria = reportePDF.startPage(configuracionPaginaIntroductoria);

                Canvas constructorGraficoIntroductoria = paginaIntroductoria.getCanvas();
                TextPaint textoDescriptivo = new TextPaint();
                Paint brochaTitulo = new Paint();

                brochaTitulo.setTextSize(42);
                textoDescriptivo.setTextSize(32);

                //Esto es para indicarle el tipo de letra y si quiere agregarle un estilo como una negrita, cursiva, etc.
                brochaTitulo.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
                constructorGraficoIntroductoria.drawText("Reporte de Usuario", 480, 200, brochaTitulo);

                String descripcion = "Saludos estimados(as). \nEste documento corresponde a un reporte sobre los inicios de sesión que son -" +
                        "\npertenecientes a los usuarios(as) que utilizan la aplicación móvil de la munici-" +
                        "\npalidad de Turrialba, los cuales están desglosados a partir de las siguientes tablas.";

                StaticLayout plantillaIntroductoria = StaticLayout.Builder
                        .obtain(descripcion, 0, descripcion.length(), textoDescriptivo, largoPagina)
                        .setAlignment(Layout.Alignment.ALIGN_NORMAL).build();

                constructorGraficoIntroductoria.save();

                /* Esto sirve para poder indicar, donde se debe de mover el objeto en los ejes: (X, Y), -
                 * respectivamente. En este caso, se le esta colocando este comando para que la descripción -
                 * y el titulo principal sepan donde tienen que dirigirse en la primera página. */
                constructorGraficoIntroductoria.translate(25, 300);
                plantillaIntroductoria.draw(constructorGraficoIntroductoria);
                constructorGraficoIntroductoria.restore();
                reportePDF.finishPage(paginaIntroductoria);


                //Configuración de la segunda página:
                PdfDocument.PageInfo configuracionPagina = new PdfDocument.PageInfo.Builder(largoPagina, alturaPagina, 2).create();
                PdfDocument.Page pagina = reportePDF.startPage(configuracionPagina);

                Canvas constructorGrafico = pagina.getCanvas();
                TextPaint brochaContenido = new TextPaint();
                Paint brochaEncabezado = new Paint();
                Paint brochaBorde = new Paint();

                brochaContenido.setColor(Color.BLACK);
                brochaContenido.setTextSize(21);

                brochaEncabezado.setColor(Color.GREEN);
                brochaEncabezado.setStyle(Paint.Style.FILL);

                brochaBorde.setColor(Color.BLACK);
                brochaBorde.setStyle(Paint.Style.STROKE);
                brochaBorde.setStrokeWidth(5);

                String[] Titulos = { "Nombre Apellido:", "Cédula:", "Correo Electrónico:", "Departamento:", "Rol:",
                        "Fecha Creación:", "Fecha Inicio Sesión:", "Ultima Conexión:" };

                //Este for se encarga de colocar los encabezados dentro de la primera tabla.
                for(int a = 0; a < columnas; a++) {
                    int izquierdaEncabezado = margenX_Izquierdo + a * anchoCelda;
                    int derechaEncabezado = izquierdaEncabezado + anchoCelda;
                    int arribaEncabezado = margenY_Superior;
                    int abajoEncabezado = arribaEncabezado + alturaCeldaFija;

                    constructorGrafico.drawRect(izquierdaEncabezado, arribaEncabezado, derechaEncabezado, abajoEncabezado, brochaEncabezado);
                    constructorGrafico.drawRect(izquierdaEncabezado, arribaEncabezado, derechaEncabezado, abajoEncabezado, brochaBorde);

                    StaticLayout configuracionTitulo = StaticLayout.Builder.
                            obtain(Titulos[a], 0, Titulos[a].length(), brochaContenido, anchoCelda - 20).
                            setAlignment(Layout.Alignment.ALIGN_CENTER).build();

                    constructorGrafico.save();

                    /* Esto sirve para poder indicar, donde se debe de mover el objeto en los ejes: (X, Y), -
                     * respectivamente. En este caso, se le esta colocando este comando para que los titulos -
                     * sepan donde tienen que dirigirse, los cuales, deberian estar en las celdas que son de -
                     * color verde. */
                    constructorGrafico.translate(izquierdaEncabezado + 10, arribaEncabezado + 20);
                    configuracionTitulo.draw(constructorGrafico);
                    constructorGrafico.restore();
                }

                posicionY_Actual += alturaCeldaActual;

                /* Este for se encarga de obtener todos los datos que selecciono el usuario(a) -
                 * que están dentro de una lista, para que así se puedan colocar dentro de una -
                 * tabla con otro for respectivamente. */
                for(int b = 0; b < Lista_Usuarios.size(); b++) {
                    ExtensionInicioSesionEntitie registro = Lista_Usuarios.get(b);

                    Nombre = registro.getNombre().trim();
                    Apellidos = registro.getApellido_1().trim() + " " + registro.getApellido_2().trim();
                    Cedula = registro.getCedula().trim();

                    Correo = registro.getCorreo_Electronico().trim();
                    Departamento = registro.getDepartamento().trim();
                    Rol = registro.getNombre_Rol().trim();

                    FechaCreacion = registro.getFecha_Creacion().trim().replace("T", " ");
                    FechaInicioSesion = registro.getFecha_Inicio_Sesion().trim().substring(0, 10);
                    UltimaConexion = registro.getUltima_Conexion().trim().replace("T", " ");

                    String[] Datos = {
                            Nombre + " " + Apellidos, Cedula, Correo, Departamento,
                            Rol, FechaCreacion, FechaInicioSesion, UltimaConexion
                    };

                    /* Esta validación sirve para saber, si la posición actual de Y (que esta relacionada aqui con la información), -
                     * es mayor a la altura de la página, entonces quiere decir que se necesita hacer otra página para poder seguir -
                     * colocando la información que hace falta respectivamente. Además, la razón por la cual la variable: -
                     * "posicionY_Actual", esta sumando otra vez la altura de la celda actual, es porque dicha suma permite evitar -
                     * que la información pueda sobrepasarse del limite de una página.
                     *
                     * Por ejemplo:
                     * Digamos que el usuario(a) ha selecionado 30 datos sobre los inicios de sesión y presiono el botón de confirmar, en ese -
                     * momento, el sistema haria el proceso con total normalidad. Sin embargo, si no contara con que la posicion Y actual sume -
                     * la altura de la celda, y solo fuera esta validación: "posicionY_Actual > alturaPagina", la aplicación seguiria colocando -
                     * los datos en las tablas y en un punto, los datos restantes se estarian colocando fuera de los limites que contenia dicha -
                     * página (o hoja), haciendo que se pierda esa información. Por esa razón, es que es necesario sumar otra vez la posición Y -
                     * actual con la altura de la celda actual respectivamente. */
                    if(posicionY_Actual + alturaCeldaActual > alturaPagina) {
                        reportePDF.finishPage(pagina);
                        numeroPagina++;

                        configuracionPagina = new PdfDocument.PageInfo.Builder(largoPagina, alturaPagina, numeroPagina).create();
                        pagina = reportePDF.startPage(configuracionPagina);
                        constructorGrafico = pagina.getCanvas();

                        /* La razón por la cual la posicion Y actual guarda la medida que tiene el margen Y superior -
                         * es para poder resetearlo y evitar que vuelva a colocar una fila con los encabezados de una -
                         * tabla respectivamente. */
                        posicionY_Actual = margenY_Superior;

                        //Este for se encarga de colocar nuevamente los encabezados dentro de una tabla.
                        for(int c = 0; c < columnas; c++) {
                            int izquierdaEncabezado = margenX_Izquierdo + c * anchoCelda;
                            int derechaEncabezado = izquierdaEncabezado + anchoCelda;
                            int arribaEncabezado = posicionY_Actual;
                            int abajoEncabezado = arribaEncabezado + alturaCeldaFija;

                            constructorGrafico.drawRect(izquierdaEncabezado, arribaEncabezado, derechaEncabezado, abajoEncabezado, brochaEncabezado);
                            constructorGrafico.drawRect(izquierdaEncabezado, arribaEncabezado, derechaEncabezado, abajoEncabezado, brochaBorde);

                            StaticLayout configuracionTitulo = StaticLayout.Builder.
                                    obtain(Titulos[c], 0, Titulos[c].length(), brochaContenido, anchoCelda - 20).
                                    setAlignment(Layout.Alignment.ALIGN_CENTER).build();

                            constructorGrafico.save();

                            /* Esto sirve para poder indicar, donde se debe de mover el objeto en los ejes: (X, Y), -
                             * respectivamente. En este caso, se le esta colocando este comando para que los titulos -
                             * sepan donde tienen que dirigirse, los cuales, deberian estar en las celdas que son de -
                             * color verde. */
                            constructorGrafico.translate(izquierdaEncabezado + 10, arribaEncabezado + 20);
                            configuracionTitulo.draw(constructorGrafico);
                            constructorGrafico.restore();
                        }

                        posicionY_Actual += alturaCeldaActual;
                    }

                    /* Este for se encarga de colocar todos los datos que selecciono el usuario(a) -
                     * dentro de la tabla que se esta creando. */
                    for(int d = 0; d < Datos.length; d++) {
                        int izquierda = margenX_Izquierdo + d * anchoCelda;
                        int arriba = posicionY_Actual - 82;
                        int derecha = izquierda + anchoCelda;
                        int abajo = arriba + alturaCeldaActual;

                        constructorGrafico.drawRect(izquierda, arriba, derecha, abajo, brochaBorde);

                        StaticLayout configuracionTexto = StaticLayout.Builder.
                                obtain(Datos[d], 0, Datos[d].length(), brochaContenido, anchoCelda - 20).
                                setAlignment(Layout.Alignment.ALIGN_NORMAL).build();

                        constructorGrafico.save();

                        /* Esto sirve para poder indicar, donde se debe de mover el objeto en los ejes: (X, Y), -
                         * respectivamente. En este caso, se le esta colocando este comando para que los datos que -
                         * habia seleccionado el usuario(a) sepan donde tienen que dirigirse, los cuales, deberian -
                         * estar en las celdas que son de color blanco. */
                        constructorGrafico.translate(izquierda + 10, arriba + 20);
                        configuracionTexto.draw(constructorGrafico);
                        constructorGrafico.restore();
                    }

                    posicionY_Actual += alturaCeldaActual;
                }


                reportePDF.finishPage(pagina);
                reportePDF.writeTo(lectorArchivo);
                reportePDF.close();


                /* |=============================| Creación del documento PDF de forma temporal: |=============================| */
                byte[] bytesArchivoPDF = lectorArchivo.toByteArray();
                int numero = Integer.parseInt(idDocumentoRecorrido);

                /* Aqui lo que se esta haciendo es crear un archivo en blanco para poder almacenar, los datos del -
                 * archivo PDF. Además, esto se esta colocando dentro del cache del proyecto (osea la aplicación), -
                 * para así tenerlo almacenado de forma temporal respectivamente. */
                File archivoPDF = new File(getCacheDir(), "Temporal-Reporte-Usuarios-MuniTurrialba-Actualizado-" + numero + ".pdf");

                /* Aqui lo que se esta haciendo es crear un lector para poder acceder a dicho archivo que se creo -
                 * anteriormente. Y luego de eso, con dicho lector se podrá colocar la información (que son los -
                 * bytes) sobre el documento PDF. Además se cierra para evitar problemas y por buenas prácticas. */
                FileOutputStream lectorArchivoTemporal = new FileOutputStream(archivoPDF);
                lectorArchivoTemporal.write(bytesArchivoPDF);
                lectorArchivoTemporal.close();

                /* Aqui lo que se esta haciendo es crear un URI que nos servira para poder acceder de forma segura y temporal -
                 * al documento PDF, esto por medio del comando: FileProvider.getUriForFile, el cual nos permitira acceder a -
                 * la ruta exacta de donde esta el archivo que contiene ese documento PDF.
                 *
                 * NOTA: Ahora, cabe aclarar que el getPackageName() + ".provider" es para tener el permiso y el acceso a esa -
                 * ruta, el cual funciona gracias a la configuración que se realizo en el manifest llamado: <provider>. Además, -
                 * es necesario crear un archivo XML para colocar las rutas, en este caso para el cache. Ahora, si resulta que -
                 * uno de esos dos no esta, entonces no se podria realizar este proceso respectivamente. */
                Uri uriActualizado = FileProvider.getUriForFile(this, getPackageName() + ".provider", archivoPDF);


                //Luego de eso, simplemente se usa un intent para llevar ese URI hacia a: ReporteUsuarioFragment.
                Intent intentActualizarReporte = new Intent(ReporteUsuarioEditarActivity.this, ReporteriaActivity.class);
                intentActualizarReporte.putExtra("Documento_PDF", uriActualizado.toString());
                intentActualizarReporte.putParcelableArrayListExtra("DocumentoPDF_Y_ListaDatos", Lista_Usuarios);
                intentActualizarReporte.putExtra("idDocumento", idDocumentoRecorrido.trim());
                intentActualizarReporte.putExtra("Seccion_A_Mostrar", "Usuarios");


                /* Aqui lo que se esta haciendo es recorrer toda la lista de los datos utilizados para generar (o modificar) -
                 * los inicios de sesión de los usuarios(as), de forma que ahora se valide cual de todos ellos es el que -
                 * coincide con el reporte de usuario que habia sido seleccionado para actualizarse. De modo que ahora se -
                 * pueda eliminar ese antiguo documento y lista de datos para evitar una confunsión a la hora de llevar -
                 * el reporte actualizado con su lista de datos hacia la clase: ReporteUsuarioFragment respectivamente. */
                ReporteUsuarioEntitie listaEliminar = null;
                ExtensionReporteUsuarioEntitie datoEliminar = null;

                for(ExtensionReporteUsuarioEntitie listaReporte : respaldoReporteUsuario) {
                    Uri documentoPDF_Recorrido = listaReporte.getDocumentoPDF();

                    if(documentoPDF_Recorrido.equals(Uri.parse(documentoRecorrido))) {
                        datoEliminar = listaReporte;
                    }
                }

                for(ReporteUsuarioEntitie listaDocumentoPDF : documentosPDF) {
                    String documentoPDF_Recorrido = listaDocumentoPDF.getDocumentoPDF();

                    if(documentoPDF_Recorrido.contains(documentoRecorrido)) {
                        listaEliminar = listaDocumentoPDF;
                    }
                }

                respaldoReporteUsuario.remove(datoEliminar);
                documentosPDF.remove(listaEliminar);


                /* Se resetean estas variables para evitar posibles enredos, y también porque es -
                 * una buena práctica. */
                if(ListaDatosRecorrido != null) {
                    ListaDatosRecorrido.clear();
                }

                datosOrdenados.clear();
                listaTemporal = null;
                listaIdTemporal = null;
                listaDocumentoTemporal = null;
                Autorizacion = false;

                startActivity(intentActualizarReporte);

                finish();

            } else {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ReporteUsuarioEditarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero en este momento no es posible actualizar el reporte debido a que no se selecciono ningún dato respectivamente.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }

        } catch (Exception error) {
            reporteUsuariosEditarBinding.txtTituloEditarUsuarios.setVisibility(GONE);
            reporteUsuariosEditarBinding.hsvScrollHorizontalEditarReporteUsuario.setVisibility(GONE);
            reporteUsuariosEditarBinding.hsvScrollHorizontalBotonesEditarReporteUsuario.setVisibility(GONE);

            reporteUsuariosEditarBinding.btnSeleccionarUsuarioEmpleadoEditarReportesUsuarios.setVisibility(GONE);
            reporteUsuariosEditarBinding.btnEditarReporteUsuario.setVisibility(GONE);

            reporteUsuariosEditarBinding.imgFotoEditarReportesUsuarios.setVisibility(VISIBLE);
            reporteUsuariosEditarBinding.txtMensajeEditarReportesUsuarios.setVisibility(VISIBLE);

            reporteUsuariosEditarBinding.imgFotoEditarReportesUsuarios.setImageResource(R.drawable.icono_contenido_no_disponible);
            reporteUsuariosEditarBinding.txtMensajeEditarReportesUsuarios.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ReporteUsuarioEditarActivity.this);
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


    /* Metodo que sirve para eliminar los inicios de sesión del reporte dentro de la aplicación -
     * móvil respectivamente. */
    private void EliminarReporte() {
        try {
            Integer cantidadChecks = 0;
            ExtensionInicioSesionEntitie datoSeleccionado = null;
            ArrayList<ExtensionInicioSesionEntitie> datosEliminar = new ArrayList<>();

            /* Aqui lo que esta haciendo es recorrer toda la tabla en donde están los inicios de -
             * sesión para buscar aquellos datos que fueron seleccionados por el usuario(a). */
            for(int i = 0; i < reporteUsuariosEditarBinding.tblTablaEditarReporteUsuario.getChildCount(); i++) {
                TableRow reportesDatos = (TableRow) reporteUsuariosEditarBinding.tblTablaEditarReporteUsuario.getChildAt(i);
                CheckBox seleccionReportes = (CheckBox) reportesDatos.getChildAt(0);


                if(seleccionReportes.isChecked()) {
                    cantidadChecks += 1;
                    datoSeleccionado = (ExtensionInicioSesionEntitie) seleccionReportes.getTag();
                    datosEliminar.add(datoSeleccionado);
                }
            }

            //Aqui valida si realmente el usuario(a) selecciono los inicios de sesión que quiere eliminar.
            if(cantidadChecks != 0 && datoSeleccionado != null) {
                for(int i = 0; i < datosEliminar.size(); i++) {
                    datosOrdenados.remove(datosEliminar.get(i));
                }

                MostrarContenidoReporte();

            } else {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ReporteUsuarioEditarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero en este momento no es posible eliminar el registro debido a que no se selecciono ninguno.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }

        } catch (Exception error) {
            reporteUsuariosEditarBinding.txtTituloEditarUsuarios.setVisibility(GONE);
            reporteUsuariosEditarBinding.hsvScrollHorizontalEditarReporteUsuario.setVisibility(GONE);
            reporteUsuariosEditarBinding.hsvScrollHorizontalBotonesEditarReporteUsuario.setVisibility(GONE);

            reporteUsuariosEditarBinding.btnSeleccionarUsuarioEmpleadoEditarReportesUsuarios.setVisibility(GONE);
            reporteUsuariosEditarBinding.btnEditarReporteUsuario.setVisibility(GONE);

            reporteUsuariosEditarBinding.imgFotoEditarReportesUsuarios.setVisibility(VISIBLE);
            reporteUsuariosEditarBinding.txtMensajeEditarReportesUsuarios.setVisibility(VISIBLE);

            reporteUsuariosEditarBinding.imgFotoEditarReportesUsuarios.setImageResource(R.drawable.icono_contenido_no_disponible);
            reporteUsuariosEditarBinding.txtMensajeEditarReportesUsuarios.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ReporteUsuarioEditarActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible eliminar otro registro en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }


    //Metodo que sirve para añadir un nuevo registro de inicio de sesión respectivamente.
    private void VistaOtroRegistro() {
        try {
            ExtensionInicioSesionEntitie datoSeleccionado = null;
            ArrayList<ExtensionInicioSesionEntitie> Lista_Usuarios_Temporal = new ArrayList<>();

            /* Aqui lo que esta haciendo es buscar y guardar todos los datos seleccionados dentro de una lista llamada: -
             * "Lista_Usuarios_Temporal", el cual contiene la lista original previo a los nuevos datos que el usuario(a) -
             * podria añadir. */
            for(int i = 0; i < reporteUsuariosEditarBinding.tblTablaEditarReporteUsuario.getChildCount(); i++) {
                TableRow registroDatos = (TableRow) reporteUsuariosEditarBinding.tblTablaEditarReporteUsuario.getChildAt(i);
                CheckBox seleccionDato = (CheckBox) registroDatos.getChildAt(0);


                if(seleccionDato.isChecked()) {
                    datoSeleccionado = (ExtensionInicioSesionEntitie) seleccionDato.getTag();
                    Lista_Usuarios_Temporal.add(datoSeleccionado);
                }
            }


            if(datoSeleccionado != null) {
                /* Se transforma esa lista original en un Json para que se guarde en la variable estatica conocida como: -
                 * "listaTemporal", esto con el próposito de contener dichos datos y evitar que se pierdan. */
                listaTemporal = null;
                listaIdTemporal = null;
                listaDocumentoTemporal = null;

                listaTemporal = gson.toJson(Lista_Usuarios_Temporal);
                listaIdTemporal = gson.toJson(idDocumentoRecorrido);
                listaDocumentoTemporal = gson.toJson(documentoRecorrido);

                /* Se resetean estas variables para evitar posibles enredos, y también porque es -
                 * una buena práctica. */
                if(ListaDatosRecorrido != null) {
                    ListaDatosRecorrido.clear();
                }

                datosOrdenados.clear();
                Lista_Usuarios.clear();
                Autorizacion = false;

                Intent intentOtroRegistro = new Intent(ReporteUsuarioEditarActivity.this, ReporteUsuarioInfoActivity.class);

                intentOtroRegistro.putExtra("Tipo_De_Accion", "Editar_ReporteUsuario");
                intentOtroRegistro.putExtra("Regresar", "ReporteUsuarioEditar");

                startActivity(intentOtroRegistro);

                finish();

            } else {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ReporteUsuarioEditarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero en este momento no es posible añadir otro registro debido a que no se selecciono ningún dato respectivamente.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }

        } catch (Exception error) {
            reporteUsuariosEditarBinding.txtTituloEditarUsuarios.setVisibility(GONE);
            reporteUsuariosEditarBinding.hsvScrollHorizontalEditarReporteUsuario.setVisibility(GONE);
            reporteUsuariosEditarBinding.hsvScrollHorizontalBotonesEditarReporteUsuario.setVisibility(GONE);

            reporteUsuariosEditarBinding.btnSeleccionarUsuarioEmpleadoEditarReportesUsuarios.setVisibility(GONE);
            reporteUsuariosEditarBinding.btnEditarReporteUsuario.setVisibility(GONE);

            reporteUsuariosEditarBinding.imgFotoEditarReportesUsuarios.setVisibility(VISIBLE);
            reporteUsuariosEditarBinding.txtMensajeEditarReportesUsuarios.setVisibility(VISIBLE);

            reporteUsuariosEditarBinding.imgFotoEditarReportesUsuarios.setImageResource(R.drawable.icono_contenido_no_disponible);
            reporteUsuariosEditarBinding.txtMensajeEditarReportesUsuarios.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ReporteUsuarioEditarActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible añadir otro registro en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }
}
