package com.proyectotcu.muniturrialba.index;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.proyectotcu.muniturrialba.MainActivity;
import com.proyectotcu.muniturrialba.R;
import com.proyectotcu.muniturrialba.databinding.ActivityRegistroBinding;
import com.proyectotcu.muniturrialba.manejoAPI.ConexionAPI;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.UsuarioEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.UsuarioInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class RegistroActivity extends AppCompatActivity {

    //Variable para usar el ViewBinding de esta clase.
    private ActivityRegistroBinding registroBinding;

    //Variables globales:
    String textoNombre, textoApellido_1, textoApellido_2, textoEdad,
           textoCedula, textoTelefono, textoCorreo, textoContraseña;


    //Interfaz que contiene los métodos de la entidad usuario.
    UsuarioInterface usuarioInterface;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        registroBinding = ActivityRegistroBinding.inflate(getLayoutInflater());
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(registroBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_Registro), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Sirve para que la aplicación siempre este en vertical:
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        registroBinding.btnRegistraCuenta.setOnClickListener(v -> RealizarRegistro());

        //Esto sirve para detectar cuando el usuario(a) quiera regresarse hacia atrás:
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Intent intentInicio = new Intent(RegistroActivity.this, MainActivity.class);

                startActivity(intentInicio);

                finish();
            }
        });
    }


    /* Este metodo sirve para poder realizar el registro hacia -
     * la aplicación móvil respectivamente. */
    private void RealizarRegistro() {
        boolean respuestaValidacion = ValidarRegistro();
        if (respuestaValidacion != false) {

            //Aqui se realiza la conexión del API.
            usuarioInterface = ConexionAPI.Conexion_API(this, false);

            /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para registrar el usuario(a) -
             * desde el API. */
            UsuarioEntitie usuarioEntitie = new UsuarioEntitie(textoNombre, textoApellido_1, textoApellido_2,
                    Integer.parseInt(textoEdad), textoCedula, textoTelefono, textoCorreo, textoContraseña,
                    null, 3);

            Call<UsuarioEntitie> registrarUsuario = usuarioInterface.registrarUsuario(usuarioEntitie);

            registrarUsuario.enqueue(new Callback<UsuarioEntitie>() {
                @Override
                public void onResponse(Call<UsuarioEntitie> call, Response<UsuarioEntitie> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(RegistroActivity.this,
                                "¡La cuenta se registro exitosamente!", Toast.LENGTH_SHORT).show();

                        /* Se resetean las variables globales.
                         * Esto por temas de buenas prácticas. */
                        textoNombre = null;
                        textoApellido_1 = null;
                        textoApellido_2 = null;

                        textoEdad = null;
                        textoCedula = null;
                        textoTelefono = null;

                        textoCorreo = null;
                        textoContraseña = null;

                        /* Esto es para enviarlo al metodo principal
                         * de la aplicación móvil. */
                        VistaPrincipal();

                    } else {
                        try {
                            /* Esto permite leer el error del Body, de modo -
                             * que sirva en el debug. */
                            String error = response.errorBody().string();

                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RegistroActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero en este momento no es posible crear la cuenta debido a que:" + error.replace('"', ' ') + "\n\nPor favor, intentelo de nuevo.")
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
                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RegistroActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero no es posible crear la cuenta en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                     * Toast.makeText(RegistroActivity.this, t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                    AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RegistroActivity.this);
                    construirAlerta.setIcon(R.drawable.icono_error);
                    construirAlerta.setMessage("Pero no es posible crear la cuenta en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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


    /* Este metodo sirve para validar los datos del registro -
     * respectivamente. */
    private boolean ValidarRegistro() {
        try {
            textoNombre = registroBinding.edtxtNombre.getText().toString().trim();
            textoApellido_1 = registroBinding.edtxtApellido1.getText().toString().trim();
            textoApellido_2 = registroBinding.edtxtApellido2.getText().toString().trim();

            textoEdad =  registroBinding.edtxtEdad.getText().toString().trim();
            textoCedula = registroBinding.edtxtCedula.getText().toString().trim();
            textoTelefono = registroBinding.edtxtTelefono.getText().toString().trim();

            textoCorreo = registroBinding.edtxtCorreoRegistro.getText().toString().trim();
            textoContraseña = registroBinding.edtxtPasswordRegistro.getText().toString().trim();


            if (textoNombre.isEmpty() && textoApellido_1.isEmpty() && textoApellido_2.isEmpty() && textoEdad.isEmpty() &&
                    textoCedula.isEmpty() && textoCorreo.isEmpty() && textoContraseña.isEmpty()) {

                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RegistroActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear la cuenta debido a que todos los espacios están vacios." + "\n\nPor favor, ingrese todos los campos requeridos e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (textoNombre.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RegistroActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear la cuenta debido a que el nombre se encuentra vacio." + "\n\nPor favor, digite otra vez su nombre e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (textoApellido_1.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RegistroActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear la cuenta debido a que el primer apellido se encuentra vacio." + "\n\nPor favor, digite otra vez su primer apellido e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (textoApellido_2.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RegistroActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear la cuenta debido a que el segundo apellido se encuentra vacio." + "\n\nPor favor, digite otra vez su segundo apellido e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (textoCedula.isEmpty() || textoCedula.length() > 12) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RegistroActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear la cuenta debido a que la cédula se encuentra vacia o supera el limite." + "\n\nPor favor, digite otra vez su cédula e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (textoEdad.isEmpty() || Integer.parseInt(textoEdad) == 0 || Integer.parseInt(textoEdad) > 99) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RegistroActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear la cuenta debido a que la edad se encuentra vacia o esta incorrecta." + "\n\nPor favor, digite otra vez su edad e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (textoCorreo.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(textoCorreo).matches()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RegistroActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear la cuenta debido a que el correo electrónico se encuentra vacio o esta incorrecto." + "\n\nPor favor, digite otra vez su correo electrónico e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (textoContraseña.isEmpty() || textoContraseña.length() < 12) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RegistroActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear la cuenta debido a que la contraseña se encuentra vacia o esta incorrecta." + "\n\nPor favor, digite otra vez su contraseña e intentelo de nuevo.")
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
            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RegistroActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible crear la cuenta en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});


            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
            return false;
        }
    }


    /* Este metodo sirve para poder enviar el usuario(a) hacia al -
     * al principio de la aplicación móvil. Esto para que pueda -
     * iniciar sesión respectivamente. */
    private void VistaPrincipal() {
        Intent intentPrincipal = new Intent(RegistroActivity.this, MainActivity.class);

        startActivity(intentPrincipal);

        finish();
    }
}
