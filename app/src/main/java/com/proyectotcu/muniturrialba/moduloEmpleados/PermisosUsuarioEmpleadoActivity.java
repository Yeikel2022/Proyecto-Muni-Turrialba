package com.proyectotcu.muniturrialba.moduloEmpleados;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.proyectotcu.muniturrialba.R;
import com.proyectotcu.muniturrialba.databinding.ActivityPermisosUsuarioEmpleadoBinding;
import com.proyectotcu.muniturrialba.manejoAPI.ConexionAPI;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.PermisoEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.PermisoInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class PermisosUsuarioEmpleadoActivity extends AppCompatActivity {

    //Variable para usar el ViewBinding de esta clase.
    private ActivityPermisosUsuarioEmpleadoBinding permisosUsuario_EmpleadosCrearBinding;

    //Variables globales:
    Boolean leerActualizado, crearActualizado, actualizarActualizado, eliminarActualizado,
            descargarActualizado, compartirActualizado;

    String correoRecorrido;


    //Interfaz que contiene los métodos de la entidad permiso.
    PermisoInterface permisoInterface;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        permisosUsuario_EmpleadosCrearBinding = ActivityPermisosUsuarioEmpleadoBinding.inflate(getLayoutInflater());
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(permisosUsuario_EmpleadosCrearBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_Permisos_UsuarioEmpleado), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        permisosUsuario_EmpleadosCrearBinding.imgFotoPermisosUsuarioEmpleado.setVisibility(GONE);
        permisosUsuario_EmpleadosCrearBinding.txtMensajePermisosUsuarioEmpleado.setVisibility(GONE);

        try {
            //Sirve para que la aplicación siempre este en vertical:
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

            /* Aqui lo que se hace es mostrar los datos que tiene el empleado(a) que fue seleccionado -
             * anteriormente. */
            Intent recuperarEmpleado = getIntent();
            correoRecorrido = recuperarEmpleado.getStringExtra("Correo");


            /* Aqui lo que se esta haciendo es obtener tanto el token de acceso como del token refrescado, -
             * esto porque se va a necesitar más adelante. */
            SharedPreferences archivoXML = getSharedPreferences("Archivo_Autenticacion", Context.MODE_PRIVATE);
            String tokenAccesoGuardado = archivoXML.getString("JWT_tokenAcceso", null);
            String tokenRefrescadoGuardado = archivoXML.getString("JWT_tokenRefrescado", null);


            /* Aqui lo que se valida es si el usuario(a) puede usar o no el token refrescado, de -
             * forma que asi se pueda tener un buen manejo en cuanto al uso de los tokens, ya que -
             * como tal el que se debe de usar en primera instancia es el token de acceso. */
            if(EmpleadoFragment.empleadosPermitirTokenRefrescado == false) {
                permisoInterface = ConexionAPI.Conexion_API_Permiso_UsuarioEmpleado(this, false);

            } else {
                permisoInterface = ConexionAPI.Conexion_API_Permiso_UsuarioEmpleado(this, true);
            }

            /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para obtener los permisos del -
             * empleado(a) desde el API. */
            Call<PermisoEntitie> obtenerPermisos = permisoInterface.obtenerPermisos(correoRecorrido, tokenAccesoGuardado, tokenRefrescadoGuardado);

            obtenerPermisos.enqueue(new Callback<PermisoEntitie>() {
                @Override
                public void onResponse(Call<PermisoEntitie> call, Response<PermisoEntitie> response) {
                    if (response.isSuccessful()) {
                        Boolean permisoLeer = response.body().getLeer().booleanValue();
                        Boolean permisoCrear = response.body().getCrear().booleanValue();
                        Boolean permisoActualizar = response.body().getActualizar().booleanValue();
                        Boolean permisoEliminar = response.body().getEliminar().booleanValue();
                        Boolean permisoDescargar = response.body().getDescargar().booleanValue();
                        Boolean permisoCompartir = response.body().getCompartir().booleanValue();

                        permisosUsuario_EmpleadosCrearBinding.btnPermisoLeer.setChecked(permisoLeer);
                        permisosUsuario_EmpleadosCrearBinding.btnPermisoCrear.setChecked(permisoCrear);
                        permisosUsuario_EmpleadosCrearBinding.btnPermisoActualizar.setChecked(permisoActualizar);
                        permisosUsuario_EmpleadosCrearBinding.btnPermisoEliminar.setChecked(permisoEliminar);
                        permisosUsuario_EmpleadosCrearBinding.btnPermisoDescargar.setChecked(permisoDescargar);
                        permisosUsuario_EmpleadosCrearBinding.btnPermisoCompartir.setChecked(permisoCompartir);

                    } else {
                        try {
                            /* Esto permite leer el error del Body, de modo -
                             * que sirva en el debug. */
                            String error = response.errorBody().string();
                            int errorRaw = response.raw().code();

                            if(errorRaw == 401) {
                                EmpleadoFragment.empleadosPermitirTokenRefrescado = true;
                                error = " Se finalizo la sesión de su cuenta.";
                            }

                            permisosUsuario_EmpleadosCrearBinding.txtTituloPermisosUsuarioEmpleado.setVisibility(GONE);
                            permisosUsuario_EmpleadosCrearBinding.txtInfoPermisosUsuarioEmpleado.setVisibility(GONE);
                            permisosUsuario_EmpleadosCrearBinding.btnPermisoLeer.setVisibility(GONE);
                            permisosUsuario_EmpleadosCrearBinding.btnPermisoCrear.setVisibility(GONE);
                            permisosUsuario_EmpleadosCrearBinding.btnPermisoActualizar.setVisibility(GONE);
                            permisosUsuario_EmpleadosCrearBinding.btnPermisoEliminar.setVisibility(GONE);
                            permisosUsuario_EmpleadosCrearBinding.btnPermisoDescargar.setVisibility(GONE);
                            permisosUsuario_EmpleadosCrearBinding.btnPermisoCompartir.setVisibility(GONE);
                            permisosUsuario_EmpleadosCrearBinding.btnConfirmarPermisos.setVisibility(GONE);

                            permisosUsuario_EmpleadosCrearBinding.imgFotoPermisosUsuarioEmpleado.setVisibility(VISIBLE);
                            permisosUsuario_EmpleadosCrearBinding.txtMensajePermisosUsuarioEmpleado.setVisibility(VISIBLE);
                            permisosUsuario_EmpleadosCrearBinding.imgFotoPermisosUsuarioEmpleado.setImageResource(R.drawable.icono_contenido_no_disponible);
                            permisosUsuario_EmpleadosCrearBinding.txtMensajePermisosUsuarioEmpleado.setText(getString(R.string.ErrorFragment));

                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(PermisosUsuarioEmpleadoActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero en este momento no fue posible asignar los permisos hacia al usuario que fue seleccionado debido a que:" + error.replace('"', ' ') + "\n\nPor favor, intentelo de nuevo.")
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
                            permisosUsuario_EmpleadosCrearBinding.txtTituloPermisosUsuarioEmpleado.setVisibility(GONE);
                            permisosUsuario_EmpleadosCrearBinding.txtInfoPermisosUsuarioEmpleado.setVisibility(GONE);
                            permisosUsuario_EmpleadosCrearBinding.btnPermisoLeer.setVisibility(GONE);
                            permisosUsuario_EmpleadosCrearBinding.btnPermisoCrear.setVisibility(GONE);
                            permisosUsuario_EmpleadosCrearBinding.btnPermisoActualizar.setVisibility(GONE);
                            permisosUsuario_EmpleadosCrearBinding.btnPermisoEliminar.setVisibility(GONE);
                            permisosUsuario_EmpleadosCrearBinding.btnPermisoDescargar.setVisibility(GONE);
                            permisosUsuario_EmpleadosCrearBinding.btnPermisoCompartir.setVisibility(GONE);
                            permisosUsuario_EmpleadosCrearBinding.btnConfirmarPermisos.setVisibility(GONE);

                            permisosUsuario_EmpleadosCrearBinding.imgFotoPermisosUsuarioEmpleado.setVisibility(VISIBLE);
                            permisosUsuario_EmpleadosCrearBinding.txtMensajePermisosUsuarioEmpleado.setVisibility(VISIBLE);
                            permisosUsuario_EmpleadosCrearBinding.imgFotoPermisosUsuarioEmpleado.setImageResource(R.drawable.icono_contenido_no_disponible);
                            permisosUsuario_EmpleadosCrearBinding.txtMensajePermisosUsuarioEmpleado.setText(getString(R.string.ErrorFragment));

                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(PermisosUsuarioEmpleadoActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero no fue posible asignar los permisos hacia al usuario que fue seleccionado en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                public void onFailure(Call<PermisoEntitie> call, Throwable t) {
                    /* Sirve para ver en que fallo, el usuario(a) no lo debe ver:
                     * Toast.makeText(PermisosUsuarioEmpleadoActivity.this, t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                    permisosUsuario_EmpleadosCrearBinding.txtTituloPermisosUsuarioEmpleado.setVisibility(GONE);
                    permisosUsuario_EmpleadosCrearBinding.txtInfoPermisosUsuarioEmpleado.setVisibility(GONE);
                    permisosUsuario_EmpleadosCrearBinding.btnPermisoLeer.setVisibility(GONE);
                    permisosUsuario_EmpleadosCrearBinding.btnPermisoCrear.setVisibility(GONE);
                    permisosUsuario_EmpleadosCrearBinding.btnPermisoActualizar.setVisibility(GONE);
                    permisosUsuario_EmpleadosCrearBinding.btnPermisoEliminar.setVisibility(GONE);
                    permisosUsuario_EmpleadosCrearBinding.btnPermisoDescargar.setVisibility(GONE);
                    permisosUsuario_EmpleadosCrearBinding.btnPermisoCompartir.setVisibility(GONE);
                    permisosUsuario_EmpleadosCrearBinding.btnConfirmarPermisos.setVisibility(GONE);

                    permisosUsuario_EmpleadosCrearBinding.imgFotoPermisosUsuarioEmpleado.setVisibility(VISIBLE);
                    permisosUsuario_EmpleadosCrearBinding.txtMensajePermisosUsuarioEmpleado.setVisibility(VISIBLE);
                    permisosUsuario_EmpleadosCrearBinding.imgFotoPermisosUsuarioEmpleado.setImageResource(R.drawable.icono_contenido_no_disponible);
                    permisosUsuario_EmpleadosCrearBinding.txtMensajePermisosUsuarioEmpleado.setText(getString(R.string.ErrorFragment));

                    AlertDialog.Builder construirAlerta = new AlertDialog.Builder(PermisosUsuarioEmpleadoActivity.this);
                    construirAlerta.setIcon(R.drawable.icono_error);
                    construirAlerta.setMessage("Pero no fue posible asignar los permisos hacia al usuario que fue seleccionado en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                            .setTitle("¡Lo sentimos!");

                    construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {}});

                    AlertDialog ejecutarMensaje = construirAlerta.create();
                    ejecutarMensaje.show();
                }
            });


            //Aqui se define el botón de confirmar:
            permisosUsuario_EmpleadosCrearBinding.btnConfirmarPermisos.setOnClickListener(v -> {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(PermisosUsuarioEmpleadoActivity.this);
                construirAlerta.setIcon(R.drawable.icono_actualizar);
                construirAlerta.setMessage("¿Esta completamente seguro(a) de asignar y confirmar estos permisos para este empleado(a)?")
                        .setTitle("Asignar permisos.");

                construirAlerta.setPositiveButton("Si.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ActualizarPermisos(tokenAccesoGuardado, tokenRefrescadoGuardado);
                    }
                });

                construirAlerta.setNegativeButton("No.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Toast.makeText(PermisosUsuarioEmpleadoActivity.this, "¡No se asginaron los permisos!", Toast.LENGTH_LONG).show();
                    }
                });

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            });

        } catch (Exception error) {
            permisosUsuario_EmpleadosCrearBinding.txtTituloPermisosUsuarioEmpleado.setVisibility(GONE);
            permisosUsuario_EmpleadosCrearBinding.txtInfoPermisosUsuarioEmpleado.setVisibility(GONE);

            permisosUsuario_EmpleadosCrearBinding.btnPermisoLeer.setVisibility(GONE);
            permisosUsuario_EmpleadosCrearBinding.btnPermisoCrear.setVisibility(GONE);
            permisosUsuario_EmpleadosCrearBinding.btnPermisoActualizar.setVisibility(GONE);
            permisosUsuario_EmpleadosCrearBinding.btnPermisoEliminar.setVisibility(GONE);
            permisosUsuario_EmpleadosCrearBinding.btnPermisoDescargar.setVisibility(GONE);
            permisosUsuario_EmpleadosCrearBinding.btnPermisoCompartir.setVisibility(GONE);
            permisosUsuario_EmpleadosCrearBinding.btnConfirmarPermisos.setVisibility(GONE);

            permisosUsuario_EmpleadosCrearBinding.imgFotoPermisosUsuarioEmpleado.setVisibility(VISIBLE);
            permisosUsuario_EmpleadosCrearBinding.txtMensajePermisosUsuarioEmpleado.setVisibility(VISIBLE);
            permisosUsuario_EmpleadosCrearBinding.imgFotoPermisosUsuarioEmpleado.setImageResource(R.drawable.icono_contenido_no_disponible);
            permisosUsuario_EmpleadosCrearBinding.txtMensajePermisosUsuarioEmpleado.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(PermisosUsuarioEmpleadoActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no fue posible asignar los permisos hacia al usuario que fue seleccionado en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                Intent intentPermisosAutorizacion = new Intent(PermisosUsuarioEmpleadoActivity.this, ControlEmpleadosActivity.class);

                startActivity(intentPermisosAutorizacion);

                finish();
            }
        });
    }


    /* Metodo que sirve para actualizar los permisos del empleado(a) dentro de la aplicación -
     * móvil respectivamente. */
    private void ActualizarPermisos(String tokenAcceso, String tokenRefrescado) {
        leerActualizado = permisosUsuario_EmpleadosCrearBinding.btnPermisoLeer.isChecked();
        crearActualizado = permisosUsuario_EmpleadosCrearBinding.btnPermisoCrear.isChecked();
        actualizarActualizado = permisosUsuario_EmpleadosCrearBinding.btnPermisoActualizar.isChecked();
        eliminarActualizado = permisosUsuario_EmpleadosCrearBinding.btnPermisoEliminar.isChecked();
        descargarActualizado = permisosUsuario_EmpleadosCrearBinding.btnPermisoDescargar.isChecked();
        compartirActualizado = permisosUsuario_EmpleadosCrearBinding.btnPermisoCompartir.isChecked();

        if(EmpleadoFragment.empleadosPermitirTokenRefrescado == false) {
            permisoInterface = ConexionAPI.Conexion_API_Permiso_UsuarioEmpleado(this, false);

        } else {
            permisoInterface = ConexionAPI.Conexion_API_Permiso_UsuarioEmpleado(this, true);
        }

        PermisoEntitie permisoEntitie = new PermisoEntitie(leerActualizado, crearActualizado, actualizarActualizado,
                eliminarActualizado, descargarActualizado, compartirActualizado);

        Call<Boolean> actualizarPermisos = permisoInterface.actualizarPermisos(permisoEntitie, correoRecorrido, tokenAcceso, tokenRefrescado);

        actualizarPermisos.enqueue(new Callback<Boolean>() {
            @Override
            public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(PermisosUsuarioEmpleadoActivity.this,
                            "¡Los permisos del empleado(a) se actualizaron exitosamente!", Toast.LENGTH_SHORT).show();

                    /* Se resetean las variables globales. Esto por temas de -
                     * buenas prácticas. */
                    leerActualizado = false;
                    crearActualizado = false;
                    actualizarActualizado = false;
                    eliminarActualizado = false;
                    descargarActualizado = false;
                    compartirActualizado = false;

                    VistaRegreso();
                } else {
                    try {
                        /* Esto permite leer el error del Body, de modo -
                         * que sirva en el debug. */
                        String error = response.errorBody().string();
                        int errorRaw = response.raw().code();

                        if(errorRaw == 401) {
                            EmpleadoFragment.empleadosPermitirTokenRefrescado = true;
                            error = " Se finalizo la sesión de su cuenta.";
                        }

                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(PermisosUsuarioEmpleadoActivity.this);
                        construirAlerta.setIcon(R.drawable.icono_error);
                        construirAlerta.setMessage("Pero en este momento no es posible actualizar los permisos del usuario debido a que:" + error.replace('"', ' ') + "\n\nPor favor, intentelo de nuevo.")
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
                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(PermisosUsuarioEmpleadoActivity.this);
                        construirAlerta.setIcon(R.drawable.icono_error);
                        construirAlerta.setMessage("Pero no es posible actualizar los permisos del usuario en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                 * Toast.makeText(PermisosUsuarioEmpleadoActivity.this, t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(PermisosUsuarioEmpleadoActivity.this);
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero no es posible actualizar los permisos del usuario en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }
        });
    }


    /* Metodo que sirve para llevar el usuario(a) de regreso al fragmento de empleado -
     * respectivamente. */
    private void VistaRegreso() {
        Intent intentPermisosAutorizacion = new Intent(PermisosUsuarioEmpleadoActivity.this, ControlEmpleadosActivity.class);

        startActivity(intentPermisosAutorizacion);

        finish();
    }
}