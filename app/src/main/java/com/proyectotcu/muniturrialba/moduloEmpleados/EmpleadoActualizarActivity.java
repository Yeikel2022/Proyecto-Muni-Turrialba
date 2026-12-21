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
import android.util.Patterns;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.proyectotcu.muniturrialba.R;
import com.proyectotcu.muniturrialba.databinding.ActivityEmpleadosActualizarBinding;
import com.proyectotcu.muniturrialba.manejoAPI.ConexionAPI;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.EmpleadoEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.UsuarioEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.EmpleadoInterface;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.UsuarioInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class EmpleadoActualizarActivity extends AppCompatActivity {

    //Variable para usar el ViewBinding de esta clase.
    private ActivityEmpleadosActualizarBinding empleadosActualizarBinding;

    //Variables globales:
    String nombreRecorrido, primerApellidoRecorrido, segundoApellidoRecorrido, cedulaRecorrido, edadRecorrido, telefonoRecorrido,
            correoRecorrido, contraseñaRecorrido, rolRecorrido, departamentoRecorrido, nombreActualizada, primerApellidoActualizada,
            segundoApellidoActualizada, cedulaActualizada, edadActualizada, telefonoActualizada, correoActualizada, contraseñaActualizada,
            rolActualizada, departamentoActualizada;

    Boolean activoActualizado, activoRecorrido;


    //Interfaces que contienen los métodos de la entidad empleado y usuario.
    EmpleadoInterface empleadoInterface;
    UsuarioInterface usuarioInterface;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        empleadosActualizarBinding = ActivityEmpleadosActualizarBinding.inflate(getLayoutInflater());
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(empleadosActualizarBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_ActualizarEmpleado), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        empleadosActualizarBinding.imgFotoActualizarEmpleado.setVisibility(GONE);
        empleadosActualizarBinding.txtMensajeActualizarEmpleado.setVisibility(GONE);

        try {
            //Sirve para que la aplicación siempre este en vertical:
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

            /* Aqui lo que se hace es mostrar los datos que tiene el empleado(a) que fue seleccionado -
             * anteriormente. */
            Intent recuperarEmpleado = getIntent();
            nombreRecorrido = recuperarEmpleado.getStringExtra("Nombre");
            primerApellidoRecorrido = recuperarEmpleado.getStringExtra("Apellido1");
            segundoApellidoRecorrido = recuperarEmpleado.getStringExtra("Apellido2");

            cedulaRecorrido = recuperarEmpleado.getStringExtra("Cedula");
            edadRecorrido = recuperarEmpleado.getStringExtra("Edad");
            telefonoRecorrido = recuperarEmpleado.getStringExtra("Telefono");

            correoRecorrido = recuperarEmpleado.getStringExtra("Correo");
            contraseñaRecorrido = recuperarEmpleado.getStringExtra("Contraseña");
            rolRecorrido = recuperarEmpleado.getStringExtra("Rol");

            departamentoRecorrido = recuperarEmpleado.getStringExtra("Departamento");
            activoRecorrido = Boolean.parseBoolean(recuperarEmpleado.getStringExtra("Activo"));


            /* Aqui lo que se esta haciendo es obtener tanto el token de acceso como del token refrescado, -
             * esto porque se va a necesitar más adelante. */
            SharedPreferences archivoXML = getSharedPreferences("Archivo_Autenticacion", Context.MODE_PRIVATE);
            String tokenAccesoGuardado = archivoXML.getString("JWT_tokenAcceso", null);
            String tokenRefrescadoGuardado = archivoXML.getString("JWT_tokenRefrescado", null);


            /* Aqui lo que se esta haciendo es definir las propiedades necesarias para que pueda funcionar -
             * el spinner, el cual es el que contiene todos los tipos de roles. */
            ArrayAdapter<CharSequence> propiedadesSpinner = ArrayAdapter.createFromResource(this, R.array.listaTipo_Roles, R.layout.spinner_roles_color);
            propiedadesSpinner.setDropDownViewResource(R.layout.spinner_opciones_color);
            empleadosActualizarBinding.spRolEmpleadoActualizado.setAdapter(propiedadesSpinner);


            /* Aqui lo que se hace es mostrar los datos que tiene el empleado(a) que selecciono -
             * el usuario(a) respectivamente. */
            empleadosActualizarBinding.edtxtNombreEmpleadoActualizado.setText(nombreRecorrido);
            empleadosActualizarBinding.edtxtPrimerApellidoEmpleadoActualizado.setText(primerApellidoRecorrido);
            empleadosActualizarBinding.edtxtSegundoApellidoEmpleadoActualizado.setText(segundoApellidoRecorrido);

            empleadosActualizarBinding.edtxtCedulaEmpleadoActualizada.setText(cedulaRecorrido);
            empleadosActualizarBinding.edtxtEdadEmpleadoActualizada.setText(edadRecorrido);
            empleadosActualizarBinding.edtxtTelefonoEmpleadoActualizado.setText(telefonoRecorrido);

            empleadosActualizarBinding.edtxtCorreoEmpleadoActualizado.setText(correoRecorrido);
            empleadosActualizarBinding.edtxtPasswordEmpleadoActualizado.setText(contraseñaRecorrido);
            empleadosActualizarBinding.spRolEmpleadoActualizado.setSelection(propiedadesSpinner.getPosition(rolRecorrido));

            empleadosActualizarBinding.edtxtDepartamentoEmpleadoActualizado.setText(departamentoRecorrido);
            empleadosActualizarBinding.btnActivoEmpleado.setChecked(activoRecorrido);


            //Aqui se define el botón de actualizar y del spinner:
            empleadosActualizarBinding.btnActualizarEmpleado.setOnClickListener(v -> {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_actualizar);
                construirAlerta.setMessage("¿Esta completamente seguro(a) de actualizar este empleado(a)?")
                        .setTitle("Actualizar Empleado(a).");

                construirAlerta.setPositiveButton("Si.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ActualizarEmpleado(tokenAccesoGuardado, tokenRefrescadoGuardado);
                    }
                });

                construirAlerta.setNegativeButton("No.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Toast.makeText(EmpleadoActualizarActivity.this, "¡No se continuo con la actualización!", Toast.LENGTH_LONG).show();
                    }
                });

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            });

            empleadosActualizarBinding.spRolEmpleadoActualizado.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    rolActualizada = parent.getItemAtPosition(position).toString();
                }
                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                    rolActualizada = null;
                }
            });

        } catch (Exception error) {
            empleadosActualizarBinding.txtTituloActualizarEmpleado.setVisibility(GONE);
            empleadosActualizarBinding.edtxtNombreEmpleadoActualizado.setVisibility(GONE);
            empleadosActualizarBinding.edtxtPrimerApellidoEmpleadoActualizado.setVisibility(GONE);
            empleadosActualizarBinding.edtxtSegundoApellidoEmpleadoActualizado.setVisibility(GONE);

            empleadosActualizarBinding.edtxtCedulaEmpleadoActualizada.setVisibility(GONE);
            empleadosActualizarBinding.edtxtEdadEmpleadoActualizada.setVisibility(GONE);
            empleadosActualizarBinding.edtxtTelefonoEmpleadoActualizado.setVisibility(GONE);

            empleadosActualizarBinding.edtxtCorreoEmpleadoActualizado.setVisibility(GONE);
            empleadosActualizarBinding.edtxtPasswordEmpleadoActualizado.setVisibility(GONE);
            empleadosActualizarBinding.spRolEmpleadoActualizado.setVisibility(GONE);

            empleadosActualizarBinding.edtxtDepartamentoEmpleadoActualizado.setVisibility(GONE);
            empleadosActualizarBinding.btnActivoEmpleado.setVisibility(GONE);
            empleadosActualizarBinding.btnActualizarEmpleado.setVisibility(GONE);

            empleadosActualizarBinding.imgFotoActualizarEmpleado.setVisibility(VISIBLE);
            empleadosActualizarBinding.txtMensajeActualizarEmpleado.setVisibility(VISIBLE);

            empleadosActualizarBinding.imgFotoActualizarEmpleado.setImageResource(R.drawable.icono_contenido_no_disponible);
            empleadosActualizarBinding.txtMensajeActualizarEmpleado.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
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
                Intent intentEmpleado = new Intent(EmpleadoActualizarActivity.this, ControlEmpleadosActivity.class);

                startActivity(intentEmpleado);

                finish();
            }
        });
    }


    /* Metodo que sirve para actualizar un empleado(a) dentro de la aplicación -
     * móvil respectivamente. */
    private void ActualizarEmpleado(String tokenAcceso, String tokenRefrescado) {
        int rol = 0;

        nombreActualizada = empleadosActualizarBinding.edtxtNombreEmpleadoActualizado.getText().toString().trim();
        primerApellidoActualizada = empleadosActualizarBinding.edtxtPrimerApellidoEmpleadoActualizado.getText().toString().trim();
        segundoApellidoActualizada = empleadosActualizarBinding.edtxtSegundoApellidoEmpleadoActualizado.getText().toString().trim();

        cedulaActualizada = empleadosActualizarBinding.edtxtCedulaEmpleadoActualizada.getText().toString().trim();
        edadActualizada = empleadosActualizarBinding.edtxtEdadEmpleadoActualizada.getText().toString().trim();
        telefonoActualizada = empleadosActualizarBinding.edtxtTelefonoEmpleadoActualizado.getText().toString().trim();

        correoActualizada = empleadosActualizarBinding.edtxtCorreoEmpleadoActualizado.getText().toString().trim();
        contraseñaActualizada = empleadosActualizarBinding.edtxtPasswordEmpleadoActualizado.getText().toString().trim();
        departamentoActualizada = empleadosActualizarBinding.edtxtDepartamentoEmpleadoActualizado.getText().toString().trim();
        activoActualizado = empleadosActualizarBinding.btnActivoEmpleado.isChecked();

        boolean respuestaValidacion = ValidarEmpleado(nombreActualizada, primerApellidoActualizada, segundoApellidoActualizada, cedulaActualizada,
                edadActualizada, correoActualizada, contraseñaActualizada, rolActualizada, departamentoActualizada, activoActualizado);

        if(respuestaValidacion != false) {

            /* Aqui lo que se valida es si el usuario(a) puede usar o no el token refrescado, de -
             * forma que asi se pueda tener un buen manejo en cuanto al uso de los tokens, ya que -
             * como tal el que se debe de usar en primera instancia es el token de acceso. */
            if(EmpleadoFragment.empleadosPermitirTokenRefrescado == false) {
                usuarioInterface = ConexionAPI.Conexion_API(this, false);
                empleadoInterface = ConexionAPI.Conexion_API_Empleado(this, false);

            } else {
                usuarioInterface = ConexionAPI.Conexion_API(this, true);
                empleadoInterface = ConexionAPI.Conexion_API_Empleado(this, true);
            }

            /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para actualizar el empleado(a) -
             * desde el API. */
            if(rolActualizada.toLowerCase().equals("Moderador".toLowerCase())) {
                rol = 1;
            }

            if(rolActualizada.toLowerCase().equals("Administrador".toLowerCase())) {
                rol = 2;
            }

            if(rolActualizada.toLowerCase().equals("Empleado".toLowerCase())) {
                rol = 3;
            }

            UsuarioEntitie usuarioEntitie = new UsuarioEntitie(nombreActualizada, primerApellidoActualizada, segundoApellidoActualizada,
                    Integer.parseInt(edadActualizada), cedulaActualizada, telefonoActualizada, correoActualizada, contraseñaActualizada,
                    null, rol);

            Call<Boolean> actualizarUsuario = usuarioInterface.actualizarUsuario(usuarioEntitie, cedulaRecorrido, correoRecorrido, tokenAcceso, tokenRefrescado);

            actualizarUsuario.enqueue(new Callback<Boolean>() {
                @Override
                public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                    if (response.isSuccessful()) {
                        EmpleadoEntitie empleadoEntitie = new EmpleadoEntitie(activoActualizado, departamentoActualizada);

                        Call<Boolean> actualizarEmpleado = empleadoInterface.actualizarEmpleado(empleadoEntitie, correoActualizada, tokenAcceso, tokenRefrescado);

                        actualizarEmpleado.enqueue(new Callback<Boolean>() {
                            @Override
                            public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                                if (response.isSuccessful()) {
                                    Toast.makeText(EmpleadoActualizarActivity.this,
                                            "¡El nuevo empleado(a) se actualizo exitosamente!", Toast.LENGTH_SHORT).show();

                                    /* Se resetean las variables globales. Esto por temas de -
                                     * buenas prácticas. */
                                    nombreActualizada = null;
                                    primerApellidoActualizada = null;
                                    segundoApellidoActualizada = null;

                                    cedulaActualizada = null;
                                    edadActualizada = null;
                                    telefonoActualizada = null;

                                    correoActualizada = null;
                                    contraseñaActualizada = null;
                                    rolActualizada = null;
                                    departamentoActualizada = null;

                                    VistaRegreso();
                                } else {
                                    try {
                                        /* Esto permite leer el error del Body, de modo -
                                         * que sirva en el debug. */
                                        String error = response.errorBody().string();
                                        int errorRaw = response.raw().code();

                                        if(errorRaw == 401) {
                                            error = " Se finalizo la sesión de su cuenta.";
                                        }

                                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                                        construirAlerta.setIcon(R.drawable.icono_error);
                                        construirAlerta.setMessage("Pero en este momento no es posible actualizar el empleado(a) debido a que:" + error.replace('"', ' ') + "\n\nPor favor, intentelo de nuevo.")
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
                                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                                        construirAlerta.setIcon(R.drawable.icono_error);
                                        construirAlerta.setMessage("Pero no es posible actualizar el empleado(a) en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                                 * Toast.makeText(EmpleadoActualizarActivity.this, t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                                construirAlerta.setIcon(R.drawable.icono_error);
                                construirAlerta.setMessage("Pero no es posible actualizar el empleado(a) en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                                        .setTitle("¡Lo sentimos!");

                                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {}});

                                AlertDialog ejecutarMensaje = construirAlerta.create();
                                ejecutarMensaje.show();
                            }
                        });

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

                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero en este momento no es posible actualizar el empleado(a) debido a que:" + error.replace('"', ' ') + "\n\nPor favor, intentelo de nuevo.")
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
                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero no es posible actualizar el empleado(a) en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                     * Toast.makeText(EmpleadoActualizarActivity.this, t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                    AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                    construirAlerta.setIcon(R.drawable.icono_error);
                    construirAlerta.setMessage("Pero no es posible actualizar el empleado(a) en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                            .setTitle("¡Lo sentimos!");

                    construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {}});

                    AlertDialog ejecutarMensaje = construirAlerta.create();
                    ejecutarMensaje.show();
                }
            });
        }
    }


    //Metodo que sirve para validar los datos del empleado(a) respectivamente.
    private boolean ValidarEmpleado(String nombre, String primerApellido, String segundoApellido, String cedula, String edad,
                                    String correo, String contraseña, String rol, String departamento, boolean activo) {
        try {
            if (nombre.equals(nombreRecorrido) && primerApellido.equals(primerApellidoRecorrido) && segundoApellido.equals(segundoApellidoRecorrido) && cedula.equals(cedulaRecorrido) &&
                    edad.equals(edadRecorrido) && correo.equals(correoRecorrido) && contraseña.equals(contraseñaRecorrido) && rol.equals(rolRecorrido) && departamento.equals(departamentoRecorrido)
                    && activo == activoRecorrido) {

                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el empleado(a) debido a que están los mismos datos." + "\n\nPor favor, ingrese los nuevos cambios que desea para actualizar el empleado(a) que fue seleccionado(a) respectivamente.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (nombre.isEmpty() && primerApellido.isEmpty() && segundoApellido.isEmpty() && cedula.isEmpty() && edad.isEmpty()
                    && correo.isEmpty() && contraseña.isEmpty() && rol.equals("Seleccione el rol que quiere asignar:") &&
                    departamento.isEmpty()) {

                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el empleado(a) debido a que todos los espacios están vacios." + "\n\nPor favor, ingrese todos los campos requeridos e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (nombre.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el empleado(a) debido a que el nombre se encuentra vacio." + "\n\nPor favor, digite otra vez su nombre e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (primerApellido.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el empleado(a) debido a que el primer apellido se encuentra vacio." + "\n\nPor favor, digite otra vez su apellido e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (segundoApellido.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el empleado(a) debido a que el segundo apellido se encuentra vacio." + "\n\nPor favor, digite otra vez su apellido e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (cedula.isEmpty() || cedula.length() > 12) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el empleado(a) debido a que la cédula esta vacia o supera el limite." + "\n\nPor favor, digite otra vez su cédula e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (edad.isEmpty() || Integer.parseInt(edad) == 0 || Integer.parseInt(edad) > 99) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el empleado(a) debido a que la edad se encuentra vacia o esta incorrecta." + "\n\nPor favor, digite otra vez su edad e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (correo.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el empleado(a) debido a que el correo electrónico esta vacio o esta incorrecto." + "\n\nPor favor, digite otra vez su correo electrónico e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (contraseña.isEmpty() || contraseña.length() < 12) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el empleado(a) debido a que la contraseña esta vacia o esta incorrecta." + "\n\nPor favor, digite otra vez su contraseña e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (rol.isEmpty() || rol.equals("Seleccione el rol que quiere asignar:")) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el empleado(a) debido a que el rol se encuentra vacio." + "\n\nPor favor, digite otra vez su rol e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (departamento.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el empleado(a) debido a que el departamento se encuentra vacio." + "\n\nPor favor, digite otra vez su departamento e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }

            return true;

        } catch (Exception error) {
            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoActualizarActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible actualizar el empleado(a) en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});


            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
            return false;
        }
    }


    /* Metodo que sirve para llevar el usuario(a) de regreso al fragmento de empleado -
     * respectivamente. */
    private void VistaRegreso() {
        Intent intentEmpleados = new Intent(EmpleadoActualizarActivity.this, ControlEmpleadosActivity.class);

        startActivity(intentEmpleados);

        finish();
    }
}

