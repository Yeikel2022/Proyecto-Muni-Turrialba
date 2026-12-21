package com.proyectotcu.muniturrialba.moduloAdministracionArchivos;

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
import com.proyectotcu.muniturrialba.databinding.ActivityAdministracionArchivoBinding;
import com.proyectotcu.muniturrialba.index.MenuPrincipalActivity;
import com.proyectotcu.muniturrialba.moduloEmpleados.MensajeFragment;

import org.json.JSONObject;
import java.nio.charset.StandardCharsets;


public class AdministracionArchivosActivity extends AppCompatActivity {

    //Variable para usar el ViewBinding de esta clase.
    private ActivityAdministracionArchivoBinding administracionArchivoBinding;

    //Variable global para esta clase.
    public static Boolean mensajeAdministracionArchivo = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        administracionArchivoBinding = ActivityAdministracionArchivoBinding.inflate(getLayoutInflater());
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(administracionArchivoBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_AdministracionArchivo), (v, insets) -> {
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


            Menu itemsMenu = administracionArchivoBinding.btnVBarraNavegacionAdministracionArchivos.getMenu();
            itemsMenu.findItem(R.id.itm_Archivos_Mensaje).setVisible(false);


            /* Aqui lo que se esta haciendo es validar si el usuario(a) tiene el rol: "Moderador", -
             * "Administrador" o "Empleado". */
            if (campoRol == 1 || campoRol == 2  || campoRol == 3) {
                Integer respuestaPermisos = ValidarPermisos(campoPermisoLeer, campoPermisoCrear, campoPermisoActualizar, campoPermisoEliminar);

                if (respuestaPermisos == 5) {
                    /* Sirve para llamar el fragmento de historial de archivos y de archivos recientes, siempre y cuando el usuario(a) -
                     * presione el botón respectivo. Además de que se coloca antes el fragmento de archivo reciente de forma -
                     * predeterminada, de ahi el porque se puso el comando: "Fragmentos(new ArchivoRecienteFragment())" -
                     * respectivamente. */
                    Intent seccionRecorrida = getIntent();
                    String seccionMostrar = seccionRecorrida.getStringExtra("Seccion_A_Mostrar");

                    if ("Historial_Archivos".equals(seccionMostrar)) {
                        Fragmentos(new HistorialArchivoFragment());
                        administracionArchivoBinding.btnVBarraNavegacionAdministracionArchivos.setSelectedItemId(R.id.itm_Historial_Archivos);

                    } else if ("Archivos_Compartidos".equals(seccionMostrar)) {
                        Fragmentos(new ArchivoCompartidoFragment());
                        administracionArchivoBinding.btnVBarraNavegacionAdministracionArchivos.setSelectedItemId(R.id.itm_Archivos_Compartidos);

                    } else {
                        Fragmentos(new ArchivoRecienteFragment());
                    }

                    administracionArchivoBinding.btnVBarraNavegacionAdministracionArchivos.setOnItemSelectedListener(menuItem -> {
                        int idItem = menuItem.getItemId();

                        if (idItem == R.id.itm_Archivos_Recientes) {
                            Fragmentos(new ArchivoRecienteFragment());

                        } else if (idItem == R.id.itm_Historial_Archivos) {
                            Fragmentos(new HistorialArchivoFragment());

                        } else if (idItem == R.id.itm_Archivos_Compartidos) {
                            Fragmentos(new ArchivoCompartidoFragment());
                        }

                        return true;
                    });
                }
            }

        } catch (Exception error) {
            Menu itemsMenu = administracionArchivoBinding.btnVBarraNavegacionAdministracionArchivos.getMenu();
            itemsMenu.findItem(R.id.itm_Archivos_Recientes).setVisible(false);
            itemsMenu.findItem(R.id.itm_Historial_Archivos).setVisible(false);
            itemsMenu.findItem(R.id.itm_Archivos_Compartidos).setVisible(false);
            itemsMenu.findItem(R.id.itm_Archivos_Mensaje).setVisible(true);

            Bundle bundleMensaje = new Bundle();
            MensajeFragment mensajeFragment = new MensajeFragment();

            bundleMensaje.putString("Tipo_Mensaje", "Error");
            mensajeFragment.setArguments(bundleMensaje);

            Fragmentos(mensajeFragment);
            administracionArchivoBinding.btnVBarraNavegacionAdministracionArchivos.setSelectedItemId(R.id.itm_Archivos_Mensaje);

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(AdministracionArchivosActivity.this);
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
                Intent intentMenuPrincipal = new Intent(AdministracionArchivosActivity.this, MenuPrincipalActivity.class);

                startActivity(intentMenuPrincipal);

                finish();
            }
        });
    }


    /* Metodo que sirve para validar los permisos del usuario(a) que ha iniciado sesión, esto para -
     * poder continuar con la navegación dentro de la aplicación móvil respectivamente. */
    private Integer ValidarPermisos(Boolean Leer, Boolean Crear, Boolean Actualizar, Boolean Eliminar) {

        if(Leer == false && Crear == false && Actualizar == false && Eliminar == false) {
            Menu itemsMenu = administracionArchivoBinding.btnVBarraNavegacionAdministracionArchivos.getMenu();
            itemsMenu.findItem(R.id.itm_Archivos_Recientes).setVisible(false);
            itemsMenu.findItem(R.id.itm_Historial_Archivos).setVisible(false);
            itemsMenu.findItem(R.id.itm_Archivos_Compartidos).setVisible(false);
            itemsMenu.findItem(R.id.itm_Archivos_Mensaje).setVisible(true);

            Fragmentos(new MensajeFragment());
            administracionArchivoBinding.btnVBarraNavegacionAdministracionArchivos.setSelectedItemId(R.id.itm_Archivos_Mensaje);

            if (mensajeAdministracionArchivo != true) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(AdministracionArchivosActivity.this);
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero no tienes la autorización necesaria para visualizar estos apartados de administración de archivos.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajeAdministracionArchivo = true;
                    }});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }

            return 0;
        }


        if(Leer == false) {
            Menu itemsMenu = administracionArchivoBinding.btnVBarraNavegacionAdministracionArchivos.getMenu();
            itemsMenu.findItem(R.id.itm_Archivos_Recientes).setVisible(false);
            itemsMenu.findItem(R.id.itm_Historial_Archivos).setVisible(false);
            itemsMenu.findItem(R.id.itm_Archivos_Compartidos).setVisible(false);
            itemsMenu.findItem(R.id.itm_Archivos_Mensaje).setVisible(true);

            Fragmentos(new MensajeFragment());
            administracionArchivoBinding.btnVBarraNavegacionAdministracionArchivos.setSelectedItemId(R.id.itm_Archivos_Mensaje);

            if (mensajeAdministracionArchivo != true) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(AdministracionArchivosActivity.this);
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero no tienes la autorización necesaria para visualizar estos apartados de administración de archivos.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajeAdministracionArchivo = true;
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
        fragmentTransaction.replace(R.id.framL_PlantillaAdministracionArchivos, fragmentoSeleccionado).commit();
    }
}