package com.proyectotcu.muniturrialba.moduloEmpleados;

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
import com.proyectotcu.muniturrialba.databinding.ActivityControlEmpleadosBinding;
import com.proyectotcu.muniturrialba.index.MenuPrincipalActivity;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;


public class ControlEmpleadosActivity extends AppCompatActivity {

    //Variable para usar el ViewBinding de esta clase.
    private ActivityControlEmpleadosBinding controlEmpleadosBinding;

    //Variable global para esta clase.
    public static Boolean mensajeControlEmpleados = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        controlEmpleadosBinding = ActivityControlEmpleadosBinding.inflate(getLayoutInflater());
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(controlEmpleadosBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_ControlEmpleados), (v, insets) -> {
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


            Menu itemsMenu = controlEmpleadosBinding.btnVBarraNavegacionControlEmpleados.getMenu();
            itemsMenu.findItem(R.id.itm_Mensaje).setVisible(false);


            /* Aqui lo que se esta haciendo es validar si el usuario(a) tiene el rol: "Moderador" o
             * "Administrador". */
            if (campoRol == 1 || campoRol == 2) {
                Integer respuestaPermisos = ValidarPermisos(campoPermisoLeer, campoPermisoCrear, campoPermisoActualizar, campoPermisoEliminar);

                if (respuestaPermisos == 5) {
                    /* Sirve para llamar el fragmento de permisos de tiempo y de control de salarios, siempre y cuando el usuario(a) -
                     * presione el botón respectivo. Además de que se coloca antes el fragmento de empleados de forma predeterminada, -
                     * de ahi el porque se puso el comando: "Fragmentos(new EmpleadoFragment())" respectivamente. */
                    Intent seccionRecorrida = getIntent();
                    String seccionMostrar = seccionRecorrida.getStringExtra("Seccion_A_Mostrar");

                    if ("Permiso_Tiempo".equals(seccionMostrar)) {
                        Fragmentos(new PermisoTiempoFragment());
                        controlEmpleadosBinding.btnVBarraNavegacionControlEmpleados.setSelectedItemId(R.id.itm_PermisosTiempo);

                    } else if ("Control_Salario".equals(seccionMostrar)) {
                        Fragmentos(new ControlSalarioFragment());
                        controlEmpleadosBinding.btnVBarraNavegacionControlEmpleados.setSelectedItemId(R.id.itm_ControlSalarios);

                    } else {
                        Fragmentos(new EmpleadoFragment());
                    }

                    controlEmpleadosBinding.btnVBarraNavegacionControlEmpleados.setOnItemSelectedListener(menuItem -> {
                        int idItem = menuItem.getItemId();

                        if (idItem == R.id.itm_Empleados) {
                            Fragmentos(new EmpleadoFragment());

                        } else if (idItem == R.id.itm_PermisosTiempo) {
                            Fragmentos(new PermisoTiempoFragment());

                        } else if (idItem == R.id.itm_ControlSalarios) {
                            Fragmentos(new ControlSalarioFragment());
                        }

                        return true;
                    });
                }
            }


            //Aqui lo que se esta haciendo es validar si el usuario(a) tiene el rol: "Empleado".
            if (campoRol == 3) {
                Integer respuestaPermisos = ValidarPermisos(campoPermisoLeer, campoPermisoCrear, campoPermisoActualizar, campoPermisoEliminar);

                if (respuestaPermisos == 5) {
                    itemsMenu.findItem(R.id.itm_Empleados).setVisible(false);
                    itemsMenu.findItem(R.id.itm_ControlSalarios).setVisible(false);

                    Fragmentos(new PermisoTiempoFragment());
                    controlEmpleadosBinding.btnVBarraNavegacionControlEmpleados.setSelectedItemId(R.id.itm_PermisosTiempo);

                    controlEmpleadosBinding.btnVBarraNavegacionControlEmpleados.setOnItemSelectedListener(menuItem -> {
                        int idItem = menuItem.getItemId();

                        if (idItem == R.id.itm_PermisosTiempo) {
                            Fragmentos(new PermisoTiempoFragment());
                        }

                        return true;
                    });
                }
            }

        } catch (Exception error) {
            Menu itemsMenu = controlEmpleadosBinding.btnVBarraNavegacionControlEmpleados.getMenu();
            itemsMenu.findItem(R.id.itm_Empleados).setVisible(false);
            itemsMenu.findItem(R.id.itm_PermisosTiempo).setVisible(false);
            itemsMenu.findItem(R.id.itm_ControlSalarios).setVisible(false);
            itemsMenu.findItem(R.id.itm_Mensaje).setVisible(true);

            Bundle bundleMensaje = new Bundle();
            MensajeFragment mensajeFragment = new MensajeFragment();

            bundleMensaje.putString("Tipo_Mensaje", "Error");
            mensajeFragment.setArguments(bundleMensaje);

            Fragmentos(mensajeFragment);
            controlEmpleadosBinding.btnVBarraNavegacionControlEmpleados.setSelectedItemId(R.id.itm_Mensaje);

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ControlEmpleadosActivity.this);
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
                Intent intentMenuPrincipal = new Intent(ControlEmpleadosActivity.this, MenuPrincipalActivity.class);

                startActivity(intentMenuPrincipal);

                finish();
            }
        });
    }


    /* Metodo que sirve para validar los permisos del usuario(a) que ha iniciado sesión, esto para -
     * poder continuar con la navegación dentro de la aplicación móvil respectivamente. */
    private Integer ValidarPermisos(Boolean Leer, Boolean Crear, Boolean Actualizar, Boolean Eliminar) {

        if(Leer == false && Crear == false && Actualizar == false && Eliminar == false) {
            Menu itemsMenu = controlEmpleadosBinding.btnVBarraNavegacionControlEmpleados.getMenu();
            itemsMenu.findItem(R.id.itm_Empleados).setVisible(false);
            itemsMenu.findItem(R.id.itm_PermisosTiempo).setVisible(false);
            itemsMenu.findItem(R.id.itm_ControlSalarios).setVisible(false);
            itemsMenu.findItem(R.id.itm_Mensaje).setVisible(true);

            Fragmentos(new MensajeFragment());
            controlEmpleadosBinding.btnVBarraNavegacionControlEmpleados.setSelectedItemId(R.id.itm_Mensaje);

            if (mensajeControlEmpleados != true) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ControlEmpleadosActivity.this);
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero no tienes la autorización necesaria para visualizar estos apartados de control de empleados.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajeControlEmpleados = true;
                    }});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }

            return 0;
        }


        if(Leer == false) {
            Menu itemsMenu = controlEmpleadosBinding.btnVBarraNavegacionControlEmpleados.getMenu();
            itemsMenu.findItem(R.id.itm_Empleados).setVisible(false);
            itemsMenu.findItem(R.id.itm_PermisosTiempo).setVisible(false);
            itemsMenu.findItem(R.id.itm_ControlSalarios).setVisible(false);
            itemsMenu.findItem(R.id.itm_Mensaje).setVisible(true);

            Fragmentos(new MensajeFragment());
            controlEmpleadosBinding.btnVBarraNavegacionControlEmpleados.setSelectedItemId(R.id.itm_Mensaje);

            if (mensajeControlEmpleados != true) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ControlEmpleadosActivity.this);
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero no tienes la autorización necesaria para visualizar estos apartados de control de empleados.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mensajeControlEmpleados = true;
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
        fragmentTransaction.replace(R.id.framL_PlantillaControlEmpleados, fragmentoSeleccionado).commit();
    }
}