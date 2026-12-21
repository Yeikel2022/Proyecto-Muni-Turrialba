package com.proyectotcu.muniturrialba.moduloReporteria;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Base64;
import android.view.Menu;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.proyectotcu.muniturrialba.R;
import com.proyectotcu.muniturrialba.databinding.ActivityReporteriaBinding;
import com.proyectotcu.muniturrialba.index.MenuPrincipalActivity;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.ExtensionInicioSesionEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.ExtensionPermisoTiempoEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.ExtensionSalarioEntitie;
import com.proyectotcu.muniturrialba.moduloEmpleados.MensajeFragment;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;


public class ReporteriaActivity extends AppCompatActivity {

    //Variable para usar el ViewBinding de esta clase.
    private ActivityReporteriaBinding reporteriaBinding;

    //Variable global para esta clase.
    public static Boolean mensajeReporteria = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        reporteriaBinding = ActivityReporteriaBinding.inflate(getLayoutInflater());
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(reporteriaBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_Reporteria), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        try {
            //Sirve para que la aplicación siempre este en vertical:
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

            /* Aqui lo que se esta haciendo es obtener el token de acceso, esto porque se va a necesitar -
             * más adelante. Asimismo, el token de acceso se utilizaria para obtener toda la información -
             * que trae del usuario(a), como son: el rol y los permisos de autorización respectivamente. */
            SharedPreferences archivoXML = this.getSharedPreferences("Archivo_Autenticacion", Context.MODE_PRIVATE);
            String tokenAccesoGuardado = archivoXML.getString("JWT_tokenAcceso", null);

            String[] partesToken = tokenAccesoGuardado.split("\\.");
            String cuerpoToken = new String(Base64.decode(partesToken[1], Base64.URL_SAFE), StandardCharsets.UTF_8);
            JSONObject json = new JSONObject(cuerpoToken);

            Integer campoRol = Integer.parseInt(json.optString("rol"));
            Boolean campoPermisoLeer = Boolean.parseBoolean(json.optString("permiso_Leer"));
            Boolean campoPermisoCrear = Boolean.parseBoolean(json.optString("permiso_Crear"));
            Boolean campoPermisoActualizar = Boolean.parseBoolean(json.optString("permiso_Actualizar"));
            Boolean campoPermisoEliminar = Boolean.parseBoolean(json.optString("permiso_Eliminar"));


            Menu itemsMenu = reporteriaBinding.btnVBarraNavegacionReporteria.getMenu();
            itemsMenu.findItem(R.id.itm_Reportes_Mensaje).setVisible(false);


            /* Aqui lo que se esta haciendo es validar si el usuario(a) tiene el rol: "Moderador" o -
             * "Administrador". */
            if (campoRol == 1 || campoRol == 2) {
                Integer respuestaPermisos = ValidarPermisos(campoPermisoLeer, campoPermisoCrear, campoPermisoActualizar, campoPermisoEliminar);

                if (respuestaPermisos == 5) {
                    /* Sirve para llamar el fragmento de reporte de usuario, salarios y el de reporte de tiempo, siempre y -
                     * cuando el usuario(a) presione el botón respectivo. Además de que se coloca antes el fragmento de -
                     * reporte usuario de forma predeterminada, de ahi el porque se puso el comando: -
                     * "Fragmentos(new ReporteUsuarioFragment());" respectivamente.
                     *
                     * Además, en cada una de estas validaciones también se captura el documento PDF, el id del documento y -
                     * la lista de los datos que fueron utilizados para ese reporte en PDF, de forma que, cuando se dirigan -
                     * a sus respectivas clases, se puedan mostrar sin muchos problemas.
                     *
                     * NOTA: A diferencia de la validación del reporte de salarios y el de tiempo en donde se valida si el -
                     * documento PDF y la lista son distintos a nulos. En la sección del reporte de usuarios no se coloca -
                     * dicha validación, esto porque al no enviar en el intent de regreso la etiqueta: "Usuarios", entonces -
                     * se dirige a la seccion donde se muestra precisamente esa clase, de forma que así se evita el posible -
                     * error que puede surgir por tener las variables: "documentoPDF" y "listaDocumentoPDF" vacias o en nulo.
                     *
                     * Eso si, cable aclarar que la etiqueta: "Usuarios" si se utiliza, pero esta es cuando ya esta creado -
                     * el documento PDF, el id del documento y la lista, ya que en ese momento no daria el error por tener -
                     * las variables: "documentoPDF" y "listaDocumentoPDF" vacias o en nulo respectivamente. */
                    Intent seccionRecorrida = getIntent();
                    String seccionMostrar = seccionRecorrida.getStringExtra("Seccion_A_Mostrar");

                    if ("Usuarios".equals(seccionMostrar)) {
                        Bundle bundleReporte = new Bundle();
                        ReporteUsuarioFragment reporteUsuarioFragment = new ReporteUsuarioFragment();

                        String documentoPDF = seccionRecorrida.getStringExtra("Documento_PDF");
                        String idDocumento = seccionRecorrida.getStringExtra("idDocumento");
                        ArrayList<ExtensionInicioSesionEntitie> listaDocumentoPDF = seccionRecorrida.getParcelableArrayListExtra("DocumentoPDF_Y_ListaDatos");

                        bundleReporte.putString("Documento-PDF", documentoPDF);
                        bundleReporte.putString("idDocumento", idDocumento);
                        bundleReporte.putParcelableArrayList("ListaDatos_DocumentoPDF_Generado", listaDocumentoPDF);

                        reporteUsuarioFragment.setArguments(bundleReporte);
                        Fragmentos(reporteUsuarioFragment);

                        reporteriaBinding.btnVBarraNavegacionReporteria.setSelectedItemId(R.id.itm_Reportes_Usuarios);

                    } else if ("Salarios".equals(seccionMostrar)) {
                        ReporteSalarioFragment reporteSalarioFragment = new ReporteSalarioFragment();

                        String documentoPDF = seccionRecorrida.getStringExtra("Documento_PDF");
                        String idDocumento = seccionRecorrida.getStringExtra("idDocumento");
                        ArrayList<ExtensionSalarioEntitie> listaDocumentoPDF = seccionRecorrida.getParcelableArrayListExtra("DocumentoPDF_Y_ListaDatos");

                        if(documentoPDF == null && listaDocumentoPDF == null) {
                            Fragmentos(reporteSalarioFragment);

                        } else {
                            Bundle bundleReporte = new Bundle();
                            bundleReporte.putString("DocumentoPDF_Salario", documentoPDF);
                            bundleReporte.putString("idDocumentoSalario", idDocumento);
                            bundleReporte.putParcelableArrayList("ListaDatos_DocumentoPDF_SalarioGenerado", listaDocumentoPDF);

                            reporteSalarioFragment.setArguments(bundleReporte);
                            Fragmentos(reporteSalarioFragment);
                        }

                        reporteriaBinding.btnVBarraNavegacionReporteria.setSelectedItemId(R.id.itm_Reportes_Salarios);

                    } else if ("Permisos_Tiempo".equals(seccionMostrar)) {
                        ReportePermisoTiempoFragment reportePermisoTiempoFragment = new ReportePermisoTiempoFragment();

                        String documentoPDF = seccionRecorrida.getStringExtra("Documento_PDF");
                        String idDocumento = seccionRecorrida.getStringExtra("idDocumento");
                        ArrayList<ExtensionPermisoTiempoEntitie> listaDocumentoPDF = seccionRecorrida.getParcelableArrayListExtra("DocumentoPDF_Y_ListaDatos");

                        if(documentoPDF == null && listaDocumentoPDF == null) {
                            Fragmentos(reportePermisoTiempoFragment);

                        } else {
                            Bundle bundleReporte = new Bundle();
                            bundleReporte.putString("DocumentoPDF_Tiempo", documentoPDF);
                            bundleReporte.putString("idDocumentoTiempo", idDocumento);
                            bundleReporte.putParcelableArrayList("ListaDatos_DocumentoPDF_TiempoGenerado", listaDocumentoPDF);

                            reportePermisoTiempoFragment.setArguments(bundleReporte);
                            Fragmentos(reportePermisoTiempoFragment);
                        }

                        reporteriaBinding.btnVBarraNavegacionReporteria.setSelectedItemId(R.id.itm_Reportes_Permisos_Tiempo);

                    } else {
                        Fragmentos(new ReporteUsuarioFragment());
                    }

                    reporteriaBinding.btnVBarraNavegacionReporteria.setOnItemSelectedListener(menuItem -> {
                        int idItem = menuItem.getItemId();

                        if (idItem == R.id.itm_Reportes_Usuarios) {
                            Fragmentos(new ReporteUsuarioFragment());

                        } else if (idItem == R.id.itm_Reportes_Salarios) {
                            Fragmentos(new ReporteSalarioFragment());

                        } else if (idItem == R.id.itm_Reportes_Permisos_Tiempo) {
                            Fragmentos(new ReportePermisoTiempoFragment());
                        }

                        return true;
                    });
                }
            }

        } catch (Exception error) {
            Menu itemsMenu = reporteriaBinding.btnVBarraNavegacionReporteria.getMenu();
            itemsMenu.findItem(R.id.itm_Reportes_Usuarios).setVisible(false);
            itemsMenu.findItem(R.id.itm_Reportes_Salarios).setVisible(false);
            itemsMenu.findItem(R.id.itm_Reportes_Permisos_Tiempo).setVisible(false);
            itemsMenu.findItem(R.id.itm_Reportes_Mensaje).setVisible(true);

            Bundle bundleMensaje = new Bundle();
            MensajeFragment mensajeFragment = new MensajeFragment();

            bundleMensaje.putString("Tipo_Mensaje", "Error");
            mensajeFragment.setArguments(bundleMensaje);

            Fragmentos(mensajeFragment);
            reporteriaBinding.btnVBarraNavegacionReporteria.setSelectedItemId(R.id.itm_Reportes_Mensaje);

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ReporteriaActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible visualizar la información en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                Intent intentMenuPrincipal = new Intent(ReporteriaActivity.this, MenuPrincipalActivity.class);

                startActivity(intentMenuPrincipal);

                finish();
            }
        });
    }


    /* Metodo que sirve para validar los permisos del usuario(a) que ha iniciado sesión, esto para -
     * poder continuar con la navegación dentro de la aplicación móvil respectivamente. */
    private Integer ValidarPermisos(Boolean Leer, Boolean Crear, Boolean Actualizar, Boolean Eliminar) {

        if(Leer == false && Crear == false && Actualizar == false && Eliminar == false) {
            Menu itemsMenu = reporteriaBinding.btnVBarraNavegacionReporteria.getMenu();
            itemsMenu.findItem(R.id.itm_Reportes_Usuarios).setVisible(false);
            itemsMenu.findItem(R.id.itm_Reportes_Salarios).setVisible(false);
            itemsMenu.findItem(R.id.itm_Reportes_Permisos_Tiempo).setVisible(false);
            itemsMenu.findItem(R.id.itm_Reportes_Mensaje).setVisible(true);

            Fragmentos(new MensajeFragment());
            reporteriaBinding.btnVBarraNavegacionReporteria.setSelectedItemId(R.id.itm_Reportes_Mensaje);

            if (mensajeReporteria != true) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ReporteriaActivity.this);
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero no tienes la autorización necesaria para visualizar estos apartados de reporteria.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajeReporteria = true;
                    }});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }

            return 0;
        }


        if(Leer == false) {
            Menu itemsMenu = reporteriaBinding.btnVBarraNavegacionReporteria.getMenu();
            itemsMenu.findItem(R.id.itm_Reportes_Usuarios).setVisible(false);
            itemsMenu.findItem(R.id.itm_Reportes_Salarios).setVisible(false);
            itemsMenu.findItem(R.id.itm_Reportes_Permisos_Tiempo).setVisible(false);
            itemsMenu.findItem(R.id.itm_Reportes_Mensaje).setVisible(true);

            Fragmentos(new MensajeFragment());
            reporteriaBinding.btnVBarraNavegacionReporteria.setSelectedItemId(R.id.itm_Reportes_Mensaje);

            if (mensajeReporteria != true) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ReporteriaActivity.this);
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero no tienes la autorización necesaria para visualizar estos apartados de reporteria.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajeReporteria = true;
                    }});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }

            return 0;
        }


        //El 5 se refiere a que el usuario(a) que inicio sesión si esta autorizado(a).
        return 5;
    }


    /* Este metodo sirve para poder enviar el usuario(a) hacia a las -
     * diferentes opciones de la barra de navegación de la aplicación -
     * móvil. Básicamente es lo equivalente a usar los intents en una -
     * actividad, solo que aqui son fragmentos. */
    private void Fragmentos(Fragment fragmentoSeleccionado){
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.framL_PlantillaReporteria, fragmentoSeleccionado).commit();
    }
}