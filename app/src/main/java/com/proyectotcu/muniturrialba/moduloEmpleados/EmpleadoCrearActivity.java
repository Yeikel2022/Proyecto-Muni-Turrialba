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
import com.proyectotcu.muniturrialba.databinding.ActivityEmpleadosCrearBinding;
import com.proyectotcu.muniturrialba.manejoAPI.ConexionAPI;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.EmpleadoEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.UsuarioEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.EmpleadoInterface;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.UsuarioInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class EmpleadoCrearActivity extends AppCompatActivity {

    //Variable para usar el ViewBinding de esta clase.
    private ActivityEmpleadosCrearBinding empleadosCrearBinding;

    //Variables globales:
    String nombreIngresado, primerApellidoIngresado, segundoApellidoIngresado, cedulaIngresada,
            edadIngresada, telefonoIngresada, correoIngresada, contraseñaIngresada, rolIngresado,
            departamentoIngresado;


    //Interfaces que contienen los métodos de la entidad empleado y usuario.
    EmpleadoInterface empleadoInterface;
    UsuarioInterface usuarioInterface;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        empleadosCrearBinding = ActivityEmpleadosCrearBinding.inflate(getLayoutInflater());
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(empleadosCrearBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_CrearEmpleado), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        empleadosCrearBinding.imgFotoCrearEmpleado.setVisibility(GONE);
        empleadosCrearBinding.txtMensajeCrearEmpleado.setVisibility(GONE);

        try {
            //Sirve para que la aplicación siempre este en vertical:
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

            /* Aqui lo que se esta haciendo es obtener tanto el token de acceso como del token refrescado, -
             * esto porque se va a necesitar más adelante. */
            SharedPreferences archivoXML = getSharedPreferences("Archivo_Autenticacion", Context.MODE_PRIVATE);
            String tokenAccesoGuardado = archivoXML.getString("JWT_tokenAcceso", null);
            String tokenRefrescadoGuardado = archivoXML.getString("JWT_tokenRefrescado", null);


            /* Aqui lo que se esta haciendo es definir las propiedades necesarias para que pueda funcionar -
             * el spinner, el cual es el que contiene todos los tipos de roles. */
            ArrayAdapter<CharSequence> propiedadesSpinner = ArrayAdapter.createFromResource(this, R.array.listaTipo_Roles, R.layout.spinner_roles_color);
            propiedadesSpinner.setDropDownViewResource(R.layout.spinner_opciones_color);
            empleadosCrearBinding.spRolEmpleado.setAdapter(propiedadesSpinner);


            //Aqui se define el botón de crear y del spinner:
            empleadosCrearBinding.btnCrearEmpleado.setOnClickListener(v -> CrearNuevoEmpleado(tokenAccesoGuardado, tokenRefrescadoGuardado));
            empleadosCrearBinding.spRolEmpleado.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    rolIngresado = parent.getItemAtPosition(position).toString();
                }
                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                    rolIngresado = null;
                }
            });

        } catch (Exception error) {
            empleadosCrearBinding.txtTituloCrearEmpleado.setVisibility(GONE);
            empleadosCrearBinding.edtxtNombreEmpleado.setVisibility(GONE);
            empleadosCrearBinding.edtxtPrimerApellidoEmpleado.setVisibility(GONE);
            empleadosCrearBinding.edtxtSegundoApellidoEmpleado.setVisibility(GONE);

            empleadosCrearBinding.edtxtCedulaEmpleado.setVisibility(GONE);
            empleadosCrearBinding.edtxtEdadEmpleado.setVisibility(GONE);
            empleadosCrearBinding.edtxtTelefonoEmpleado.setVisibility(GONE);

            empleadosCrearBinding.edtxtCorreoEmpleado.setVisibility(GONE);
            empleadosCrearBinding.edtxtPasswordEmpleado.setVisibility(GONE);
            empleadosCrearBinding.spRolEmpleado.setVisibility(GONE);

            empleadosCrearBinding.edtxtDepartamentoEmpleado.setVisibility(GONE);
            empleadosCrearBinding.btnCrearEmpleado.setVisibility(GONE);

            empleadosCrearBinding.imgFotoCrearEmpleado.setVisibility(VISIBLE);
            empleadosCrearBinding.txtMensajeCrearEmpleado.setVisibility(VISIBLE);

            empleadosCrearBinding.imgFotoCrearEmpleado.setImageResource(R.drawable.icono_contenido_no_disponible);
            empleadosCrearBinding.txtMensajeCrearEmpleado.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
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
                Intent intentEmpleado = new Intent(EmpleadoCrearActivity.this, ControlEmpleadosActivity.class);

                startActivity(intentEmpleado);

                finish();
            }
        });
    }


    /* Metodo que sirve para crear un empleado(a) dentro de la aplicación -
     * móvil respectivamente. */
    private void CrearNuevoEmpleado(String tokenAcceso, String tokenRefrescado) {
        nombreIngresado = empleadosCrearBinding.edtxtNombreEmpleado.getText().toString().trim();
        primerApellidoIngresado = empleadosCrearBinding.edtxtPrimerApellidoEmpleado.getText().toString().trim();
        segundoApellidoIngresado = empleadosCrearBinding.edtxtSegundoApellidoEmpleado.getText().toString().trim();

        cedulaIngresada = empleadosCrearBinding.edtxtCedulaEmpleado.getText().toString().trim();
        edadIngresada = empleadosCrearBinding.edtxtEdadEmpleado.getText().toString().trim();
        telefonoIngresada = empleadosCrearBinding.edtxtTelefonoEmpleado.getText().toString().trim();

        correoIngresada = empleadosCrearBinding.edtxtCorreoEmpleado.getText().toString().trim();
        contraseñaIngresada = empleadosCrearBinding.edtxtPasswordEmpleado.getText().toString().trim();
        departamentoIngresado = empleadosCrearBinding.edtxtDepartamentoEmpleado.getText().toString().trim();

        boolean respuestaValidacion = ValidarEmpleado(nombreIngresado, primerApellidoIngresado, segundoApellidoIngresado,
                cedulaIngresada, edadIngresada, correoIngresada, contraseñaIngresada, rolIngresado, departamentoIngresado);

        if(respuestaValidacion != false) {
            int rol = 0;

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

            /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para crear el empleado(a) -
             * desde el API. */
            if(rolIngresado.toLowerCase().equals("Moderador".toLowerCase())) {
                rol = 1;
            }

            if(rolIngresado.toLowerCase().equals("Administrador".toLowerCase())) {
                rol = 2;
            }

            if(rolIngresado.toLowerCase().equals("Empleado".toLowerCase())) {
                rol = 3;
            }

            UsuarioEntitie usuarioEntitie = new UsuarioEntitie(nombreIngresado, primerApellidoIngresado, segundoApellidoIngresado,
                    Integer.parseInt(edadIngresada), cedulaIngresada, telefonoIngresada, correoIngresada, contraseñaIngresada, null, rol);

            Call<UsuarioEntitie> crearNuevoUsuario = usuarioInterface.crearUsuario(usuarioEntitie, tokenAcceso, tokenRefrescado);

            crearNuevoUsuario.enqueue(new Callback<UsuarioEntitie>() {
                @Override
                public void onResponse(Call<UsuarioEntitie> call, Response<UsuarioEntitie> response) {
                    if (response.isSuccessful()) {
                        EmpleadoEntitie empleadoEntitie = new EmpleadoEntitie(true, departamentoIngresado);

                        Call<EmpleadoEntitie> crearNuevoEmpleado = empleadoInterface.crearEmpleado(empleadoEntitie, correoIngresada, tokenAcceso, tokenRefrescado);

                        crearNuevoEmpleado.enqueue(new Callback<EmpleadoEntitie>() {
                            @Override
                            public void onResponse(Call<EmpleadoEntitie> call, Response<EmpleadoEntitie> response) {
                                if (response.isSuccessful()) {
                                    Toast.makeText(EmpleadoCrearActivity.this,
                                            "¡El nuevo empleado(a) se creo exitosamente!", Toast.LENGTH_SHORT).show();

                                    /* Se resetean las variables globales. Esto por temas de -
                                     * buenas prácticas. */
                                    nombreIngresado = null;
                                    primerApellidoIngresado = null;
                                    segundoApellidoIngresado = null;

                                    cedulaIngresada = null;
                                    edadIngresada = null;
                                    telefonoIngresada = null;

                                    correoIngresada = null;
                                    contraseñaIngresada = null;
                                    rolIngresado = null;
                                    departamentoIngresado = null;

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

                                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
                                        construirAlerta.setIcon(R.drawable.icono_error);
                                        construirAlerta.setMessage("Pero en este momento no es posible crear el empleado(a) debido a que:" + error.replace('"', ' ') + "\n\nPor favor, intentelo de nuevo.")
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
                                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
                                        construirAlerta.setIcon(R.drawable.icono_error);
                                        construirAlerta.setMessage("Pero no es posible crear el empleado(a) en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                            public void onFailure(Call<EmpleadoEntitie> call, Throwable t) {
                                /* Sirve para ver en que fallo, el usuario(a) no lo debe ver:
                                 * Toast.makeText(EmpleadoCrearActivity.this, t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
                                construirAlerta.setIcon(R.drawable.icono_error);
                                construirAlerta.setMessage("Pero no es posible crear el empleado(a) en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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

                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero en este momento no es posible crear el empleado(a) debido a que:" + error.replace('"', ' ') + "\n\nPor favor, intentelo de nuevo.")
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
                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero no es posible crear el empleado(a) en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                public void onFailure(Call<UsuarioEntitie> call, Throwable t) {
                    /* Sirve para ver en que fallo, el usuario(a) no lo debe ver:
                     * Toast.makeText(EmpleadoCrearActivity.this, t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                    AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
                    construirAlerta.setIcon(R.drawable.icono_error);
                    construirAlerta.setMessage("Pero no es posible crear el empleado(a) en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
    private boolean ValidarEmpleado(String nombre, String primerApellido, String segundoApellido, String cedula,
                                    String edad, String correo, String contraseña, String rol, String departamento) {
        try {
            if (nombre.isEmpty() && primerApellido.isEmpty() && segundoApellido.isEmpty() && cedula.isEmpty() && edad.isEmpty()
                    && correo.isEmpty() && contraseña.isEmpty() && rol.equals("Seleccione el rol que quiere asignar:") && departamento.isEmpty()) {

                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el empleado(a) debido a que todos los espacios están vacios." + "\n\nPor favor, ingrese todos los campos requeridos e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (nombre.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el empleado(a) debido a que el nombre se encuentra vacio." + "\n\nPor favor, digite otra vez su nombre e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (primerApellido.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el empleado(a) debido a que el primer apellido se encuentra vacio." + "\n\nPor favor, digite otra vez su apellido e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (segundoApellido.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el empleado(a) debido a que el segundo apellido se encuentra vacio." + "\n\nPor favor, digite otra vez su apellido e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (cedula.isEmpty() || cedula.length() > 12) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el empleado(a) debido a que la cédula esta vacia o supera el limite." + "\n\nPor favor, digite otra vez su cédula e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (edad.isEmpty() || Integer.parseInt(edad) == 0 || Integer.parseInt(edad) > 99) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el empleado(a) debido a que la edad se encuentra vacia o esta incorrecta." + "\n\nPor favor, digite otra vez su edad e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (correo.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el empleado(a) debido a que el correo electrónico esta vacio o esta incorrecto." + "\n\nPor favor, digite otra vez su correo electrónico e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (contraseña.isEmpty() || contraseña.length() < 12) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el empleado(a) debido a que la contraseña esta vacia o esta incorrecta." + "\n\nPor favor, digite otra vez su contraseña e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (rol.isEmpty() || rol.equals("Seleccione el rol que quiere asignar:")) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el empleado(a) debido a que el rol se encuentra vacio." + "\n\nPor favor, digite otra vez su rol e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (departamento.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el empleado(a) debido a que el departamento se encuentra vacio." + "\n\nPor favor, digite otra vez su departamento e intentelo de nuevo.")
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
            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(EmpleadoCrearActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible crear el empleado(a) en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
        Intent intentEmpleados = new Intent(EmpleadoCrearActivity.this, ControlEmpleadosActivity.class);

        startActivity(intentEmpleados);

        finish();
    }
}
