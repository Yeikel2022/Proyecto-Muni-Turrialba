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
import com.proyectotcu.muniturrialba.databinding.ActivityControlSalariosCrearBinding;
import com.proyectotcu.muniturrialba.manejoAPI.ConexionAPI;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.SalarioEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.SalarioInterface;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ControlSalarioCrearActivity extends AppCompatActivity {

    //Variable para usar el ViewBinding de esta clase.
    private ActivityControlSalariosCrearBinding salariosCrearBinding;

    //Variables globales:
    String nombreRecorrido, apellidosRecorrido, edadRecorrido, cedulaRecorrido, departamentoRecorrido,
           fechaEntregaIngresado, salarioIngresada, descripcionIngresada;


    //Interfaz que contiene los métodos de la entidad salario.
    SalarioInterface salarioInterface;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        salariosCrearBinding = ActivityControlSalariosCrearBinding.inflate(getLayoutInflater());
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(salariosCrearBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_CrearControlSalarios), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        salariosCrearBinding.imgFotoCrearSalarios.setVisibility(GONE);
        salariosCrearBinding.txtMensajeCrearSalarios.setVisibility(GONE);

        try {
            //Sirve para que la aplicación siempre este en vertical:
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

            /* Aqui lo que se esta haciendo es obtener tanto el token de acceso como del token refrescado, -
             * esto porque se va a necesitar más adelante. */
            SharedPreferences archivoXML = getSharedPreferences("Archivo_Autenticacion", Context.MODE_PRIVATE);
            String tokenAccesoGuardado = archivoXML.getString("JWT_tokenAcceso", null);
            String tokenRefrescadoGuardado = archivoXML.getString("JWT_tokenRefrescado", null);


            /* Aqui lo que se hace es mostrar los datos que tiene el empleado(a) que fue seleccionado -
             * anteriormente. */
            Intent recuperarUsuarioEmpleado = getIntent();
            nombreRecorrido = recuperarUsuarioEmpleado.getStringExtra("Nombre");
            apellidosRecorrido = recuperarUsuarioEmpleado.getStringExtra("Apellidos");
            edadRecorrido = recuperarUsuarioEmpleado.getStringExtra("Edad");
            cedulaRecorrido = recuperarUsuarioEmpleado.getStringExtra("Cedula");
            departamentoRecorrido = recuperarUsuarioEmpleado.getStringExtra("Departamento");


            /* Aqui lo que se hace es colocar la información del empleado(a) en sus respectivos -
             * campos. */
            salariosCrearBinding.txtNombreSalariosCrear.setText(nombreRecorrido);
            salariosCrearBinding.txtApellidosSalariosCrear.setText(apellidosRecorrido);
            salariosCrearBinding.txtEdadSalariosCrear.setText(edadRecorrido);
            salariosCrearBinding.txtCedulaSalariosCrear.setText(cedulaRecorrido);
            salariosCrearBinding.txtDepartamentoSalariosCrear.setText(departamentoRecorrido);


            //Aqui se definen los botones de seleccionar un empleado(a) y crear respectivamente:
            salariosCrearBinding.btnSeleccionarUsuarioEmpleadoSalarios.setOnClickListener(v -> VistaUsuarioEmpleado());
            salariosCrearBinding.btnCrearSalario.setOnClickListener(v -> CrearNuevoSalario(tokenAccesoGuardado, tokenRefrescadoGuardado));

        } catch (Exception error) {
            salariosCrearBinding.txtTituloCrearSalarios.setVisibility(GONE);
            salariosCrearBinding.txtNombreSalariosCrear.setVisibility(GONE);
            salariosCrearBinding.txtApellidosSalariosCrear.setVisibility(GONE);

            salariosCrearBinding.txtEdadSalariosCrear.setVisibility(GONE);
            salariosCrearBinding.txtCedulaSalariosCrear.setVisibility(GONE);
            salariosCrearBinding.txtDepartamentoSalariosCrear.setVisibility(GONE);

            salariosCrearBinding.edtxtFechaEntregaSalariosCrear.setVisibility(GONE);
            salariosCrearBinding.edtxtSalarioCrear.setVisibility(GONE);
            salariosCrearBinding.edtxtDescripcionSalariosCrear.setVisibility(GONE);

            salariosCrearBinding.btnSeleccionarUsuarioEmpleadoSalarios.setVisibility(GONE);
            salariosCrearBinding.btnCrearSalario.setVisibility(GONE);

            salariosCrearBinding.imgFotoCrearSalarios.setVisibility(VISIBLE);
            salariosCrearBinding.txtMensajeCrearSalarios.setVisibility(VISIBLE);

            salariosCrearBinding.imgFotoCrearSalarios.setImageResource(R.drawable.icono_contenido_no_disponible);
            salariosCrearBinding.txtMensajeCrearSalarios.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ControlSalarioCrearActivity.this);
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
                Intent intentControlSalario = new Intent(ControlSalarioCrearActivity.this, ControlEmpleadosActivity.class);

                intentControlSalario.putExtra("Seccion_A_Mostrar", "Control_Salario");

                startActivity(intentControlSalario);

                finish();
            }
        });
    }


    /* Metodo que sirve para crear un registro de salario dentro de la aplicación -
     * móvil respectivamente. */
    private void CrearNuevoSalario(String tokenAcceso, String tokenRefrescado) {
        fechaEntregaIngresado = salariosCrearBinding.edtxtFechaEntregaSalariosCrear.getText().toString().trim();
        salarioIngresada = salariosCrearBinding.edtxtSalarioCrear.getText().toString().trim();
        descripcionIngresada = salariosCrearBinding.edtxtDescripcionSalariosCrear.getText().toString().trim();

        boolean respuestaValidacion = ValidarSalario(nombreRecorrido, apellidosRecorrido, edadRecorrido, cedulaRecorrido,
                departamentoRecorrido, fechaEntregaIngresado, salarioIngresada, descripcionIngresada);

        if(respuestaValidacion != false) {

            /* Aqui lo que se valida es si el usuario(a) puede usar o no el token refrescado, de -
             * forma que asi se pueda tener un buen manejo en cuanto al uso de los tokens, ya que -
             * como tal el que se debe de usar en primera instancia es el token de acceso. */
            if(ControlSalarioFragment.controlSalario_PermitirTokenRefrescado == false) {
                salarioInterface = ConexionAPI.Conexion_API_Salario(this, false);

            } else {
                salarioInterface = ConexionAPI.Conexion_API_Salario(this, true);
            }

            /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para crear el salario -
             * desde el API. */
            SalarioEntitie salarioEntitie = new SalarioEntitie(fechaEntregaIngresado, Double.parseDouble(salarioIngresada), descripcionIngresada);

            Call<SalarioEntitie> crearNuevoSalario = salarioInterface.crearSalarios(salarioEntitie, cedulaRecorrido, tokenAcceso, tokenRefrescado);

            crearNuevoSalario.enqueue(new Callback<SalarioEntitie>() {
                @Override
                public void onResponse(Call<SalarioEntitie> call, Response<SalarioEntitie> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(ControlSalarioCrearActivity.this,
                                "¡El nuevo registro del salario se creo exitosamente!", Toast.LENGTH_SHORT).show();

                        /* Se resetean las variables globales. Esto por temas de -
                         * buenas prácticas. */
                        nombreRecorrido = null;
                        apellidosRecorrido = null;
                        edadRecorrido = null;
                        cedulaRecorrido = null;

                        departamentoRecorrido = null;
                        fechaEntregaIngresado = null;
                        salarioIngresada = null;
                        descripcionIngresada = null;

                        VistaRegreso();
                    } else {
                        try {
                            /* Esto permite leer el error del Body, de modo -
                             * que sirva en el debug. */
                            String error = response.errorBody().string();
                            int errorRaw = response.raw().code();

                            if(errorRaw == 401) {
                                ControlSalarioFragment.controlSalario_PermitirTokenRefrescado = true;
                                error = " Se finalizo la sesión de su cuenta.";
                            }

                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ControlSalarioCrearActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero en este momento no es posible crear el registro del salario debido a que:" + error.replace('"', ' ') + "\n\nPor favor, intentelo de nuevo.")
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
                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ControlSalarioCrearActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero no es posible crear el registro del salario en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                public void onFailure(Call<SalarioEntitie> call, Throwable t) {
                    /* Sirve para ver en que fallo, el usuario(a) no lo debe ver:
                     * Toast.makeText(ControlSalarioCrearActivity.this, t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                    AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ControlSalarioCrearActivity.this);
                    construirAlerta.setIcon(R.drawable.icono_error);
                    construirAlerta.setMessage("Pero no es posible crear el registro del salario en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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


    //Metodo que sirve para validar los datos del registro de salario respectivamente.
    private boolean ValidarSalario(String nombreUsuario, String apellidosUsuario, String edadUsuario, String cedulaUsuario,
                                   String departamentoUsuario, String fechaEntrega, String salario, String descripcion) {
        try {
            if (nombreUsuario == null && apellidosUsuario == null && edadUsuario == null && cedulaUsuario == null && departamentoUsuario == null &&
                    fechaEntrega.isEmpty() && salario.isEmpty() && descripcion.isEmpty()) {

                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ControlSalarioCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del salario debido a que todos los espacios están vacios." + "\n\nPor favor, ingrese todos los campos requeridos e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (nombreUsuario == null && apellidosUsuario == null && edadUsuario == null && cedulaUsuario == null && departamentoUsuario == null) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ControlSalarioCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del salario debido a que no se selecciono a ningún usuario(a)." + "\n\nPor favor, seleccione un usuario(a) e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (fechaEntrega.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ControlSalarioCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del salario debido a que la fecha de entrega se encuentra vacia." + "\n\nPor favor, digite otra vez su fecha de entrega e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            //Aqui lo se hace es validar si el salario tiene dos o un digito respectivamente.
            Pattern patronSalario = Pattern.compile("^\\d+(\\.\\d{1,2})?$");
            Matcher compararSalario = patronSalario.matcher(salario);
            if (salario.isEmpty() || !compararSalario.matches()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ControlSalarioCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del salario debido a que esta se encuentra vacia o supera los dos digitos permitidos." + "\n\nPor favor, digite otra vez su salario e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (descripcion.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ControlSalarioCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del salario debido a que la descripción se encuentra vacia." + "\n\nPor favor, digite otra vez su descripción e intentelo de nuevo.")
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
            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ControlSalarioCrearActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible crear el registro del salario en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});


            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
            return false;
        }
    }


    //Metodo que sirve para añadir un nuevo empleado(a) respectivamente.
    private void VistaUsuarioEmpleado() {
        Intent intentUsuarioEmpleado = new Intent(ControlSalarioCrearActivity.this, UsuarioEmpleadoActivity.class);

        intentUsuarioEmpleado.putExtra("Tipo_De_Accion", "Crear_Salario");
        intentUsuarioEmpleado.putExtra("Regresar", "Salario");

        startActivity(intentUsuarioEmpleado);

        finish();
    }


    /* Metodo que sirve para llevar el usuario(a) de regreso al fragmento de control -
     * de salario respectivamente. */
    private void VistaRegreso() {
        Intent intentControlSalario = new Intent(ControlSalarioCrearActivity.this, ControlEmpleadosActivity.class);

        intentControlSalario.putExtra("Seccion_A_Mostrar", "Control_Salario");

        startActivity(intentControlSalario);

        finish();
    }
}
