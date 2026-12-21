package com.proyectotcu.muniturrialba.index;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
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
import com.proyectotcu.muniturrialba.databinding.ActivityCodigoRecuperacionBinding;
import com.proyectotcu.muniturrialba.manejoAPI.ConexionAPI;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.UsuarioInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class CodigoRecuperacionActivity extends AppCompatActivity {

    //Variable para usar el ViewBinding de esta clase.
    private ActivityCodigoRecuperacionBinding codigoRecuperacionBinding;

    //Interfaz que contiene los métodos de la entidad usuario.
    UsuarioInterface usuarioInterface;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        codigoRecuperacionBinding = ActivityCodigoRecuperacionBinding.inflate(getLayoutInflater());
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(codigoRecuperacionBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_CodigoRecuperarPassword), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Sirve para que la aplicación siempre este en vertical:
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        codigoRecuperacionBinding.btnCodigoRecuperacion.setOnClickListener(v -> EnviarCodigo());

        //Esto sirve para detectar cuando el usuario(a) quiera regresarse hacia atrás:
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Intent intentRecuperarContra = new Intent(CodigoRecuperacionActivity.this, RecuperarPasswordActivity.class);

                startActivity(intentRecuperarContra);

                finish();
            }
        });
    }


    /* Metodo que sirve para enviar el codigo de recuperación que coloca el -
     * usuario(a) para poder continuar con la recuperación de su cuenta y la -
     * contraseña respectivamente. */
    private void EnviarCodigo() {
        String codigoIngresado = codigoRecuperacionBinding.edtxtCodigo.getText().toString().trim();

        boolean respuestaValidación = ValidarCodigo(codigoIngresado);
        if(respuestaValidación != false) {

            //Aqui se realiza la conexión del API.
            usuarioInterface = ConexionAPI.Conexion_API(this, false);

            /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para enviar el código -
             * de recuperación que coloco el usuario(a) desde el API. */
            Call<Boolean> enviarCodigo = usuarioInterface.enviarCodigo(codigoIngresado);

            enviarCodigo.enqueue(new Callback<Boolean>() {
                @Override
                public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                    if (response.isSuccessful()) {
                        boolean respuestaCodigo = Boolean.parseBoolean(response.body().toString());

                        if (respuestaCodigo != false) {
                            Toast.makeText(CodigoRecuperacionActivity.this,
                                    "¡El código proporcionado es correcto!", Toast.LENGTH_SHORT).show();

                            /* Aqui lo que se hace es obtener el correo electrónico que se habia -
                             * enviado desde la clase: "VistaCodigo". De forma que ahora se pueda -
                             * guardar ese correo y se envie hacia a la siguiente vista, que es -
                             * donde se va a ocupar (de ahi el getStringExtra("Correo")). */
                            Intent recuperarCorreo = getIntent();
                            String correoRecorrido = recuperarCorreo.getStringExtra("Correo");

                            VistaCambiarContraseña(correoRecorrido);
                        }
                    } else {
                        try {
                            /* Esto permite leer el error del Body, de modo -
                             * que sirva en el debug. */
                            String error = response.errorBody().string();
                            int errorRaw = response.raw().code();

                            if(errorRaw == 404) {
                                error = " El código es necesario.";
                            }

                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CodigoRecuperacionActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero en este momento no se pudo validar el código debido a que:" + error.replace('"', ' ') + "\n\nPor favor, corriga los datos e intentelo de nuevo.")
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
                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CodigoRecuperacionActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero no es posible validar el código en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                     * Toast.makeText(CodigoRecuperacionActivity.this, t.getLocalizedMessage(),
                     * Toast.LENGTH_SHORT).show(); */
                    AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CodigoRecuperacionActivity.this);
                    construirAlerta.setIcon(R.drawable.icono_error);
                    construirAlerta.setMessage("Pero no es posible validar el código en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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


    /* Este metodo sirve para validar el codigo de recuperación -
     * que esta colocando el usuario(a) respectivamente. */
    private boolean ValidarCodigo(String codigo) {
        try {
            if (codigo.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CodigoRecuperacionActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo validar el código debido a que este mismo se encuentra vacio." + "\n\nPor favor, digite otra vez el código e intentelo de nuevo.")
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
            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CodigoRecuperacionActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible validar el código en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});


            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
            return false;
        }
    }


    /* Este metodo sirve para poder enviar el usuario(a) hacia la -
     * siguiente vista del proceso de recuperar la contraseña y su -
     * cuenta en la aplicación móvil. */
    private void VistaCambiarContraseña(String correoDigitado) {
        Intent intentCodigo = new Intent(CodigoRecuperacionActivity.this, CambiarPasswordActivity.class);

        intentCodigo.putExtra("Correo", correoDigitado);

        startActivity(intentCodigo);

        finish();
    }
}