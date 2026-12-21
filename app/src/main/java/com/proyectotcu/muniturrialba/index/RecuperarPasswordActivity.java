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
import com.proyectotcu.muniturrialba.databinding.ActivityRecuperarPasswordBinding;
import com.proyectotcu.muniturrialba.manejoAPI.ConexionAPI;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.UsuarioInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class RecuperarPasswordActivity extends AppCompatActivity {

    //Variable para usar el ViewBinding de esta clase.
    private ActivityRecuperarPasswordBinding recuperarPasswordBinding;

    //Variable global para esta clase.
    String textoCorreo;

    //Interfaz que contiene los métodos de la entidad usuario.
    UsuarioInterface usuarioInterface;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        recuperarPasswordBinding = ActivityRecuperarPasswordBinding.inflate(getLayoutInflater());
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(recuperarPasswordBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_RecuperarPassword), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Sirve para que la aplicación siempre este en vertical:
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        recuperarPasswordBinding.btnRecuperarCuenta.setOnClickListener(v -> EnviarCorreo());

        //Esto sirve para detectar cuando el usuario(a) quiera regresarse hacia atrás:
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Intent intentInicio = new Intent(RecuperarPasswordActivity.this, MainActivity.class);

                startActivity(intentInicio);

                finish();
            }
        });
    }


    /* Metodo que sirve para enviar el correo electrónico que coloca el usuario(a) -
     * para poder recuperar la contraseña y su cuenta respectivamente. */
    private void EnviarCorreo() {
        textoCorreo = recuperarPasswordBinding.edtxtCorreoRecuperacion.getText().toString().trim();

        boolean respuestaValidacion = ValidarCorreo(textoCorreo);
        if(respuestaValidacion == true) {

            //Aqui se realiza la conexión del API.
            usuarioInterface = ConexionAPI.Conexion_API(this, false);

            /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para enviar el correo -
             * electrónico que coloco el usuario(a) desde el API. */
            Call<Boolean> enviarCorreo = usuarioInterface.enviarCorreo(textoCorreo);

            enviarCorreo.enqueue(new Callback<Boolean>() {
                @Override
                public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(RecuperarPasswordActivity.this,
                                "¡El correo se envio exitosamente!", Toast.LENGTH_SHORT).show();

                        VistaCodigo(textoCorreo);
                    } else {
                        try {
                            /* Esto permite leer el error del Body, de modo -
                             * que sirva en el debug. */
                            String error = response.errorBody().string();
                            int errorRaw = response.raw().code();

                            if(errorRaw == 404) {
                                error = " El correo electrónico es necesario.";
                            }

                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RecuperarPasswordActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero en este momento no se pudo enviar el correo electrónico debido a que:" + error.replace('"', ' ') + "\n\nPor favor, corriga los datos e intentelo de nuevo.")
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
                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RecuperarPasswordActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero no es posible enviar el correo electrónico en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                     * Toast.makeText(RecuperarPasswordActivity.this, t.getLocalizedMessage(),
                     * Toast.LENGTH_SHORT).show(); */
                    AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RecuperarPasswordActivity.this);
                    construirAlerta.setIcon(R.drawable.icono_error);
                    construirAlerta.setMessage("Pero no es posible enviar el correo electrónico en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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


    /* Este metodo sirve para validar el correo electrónico -
     * que esta colocando el usuario(a) respectivamente. */
    private boolean ValidarCorreo(String correo) {
        try {
            if (correo.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RecuperarPasswordActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo enviar el correo electrónico debido a que el mismo correo se encuentra vacio o esta incorrecto." + "\n\nPor favor, digite otra vez su correo electrónico e intentelo de nuevo.")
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
            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(RecuperarPasswordActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible enviar el correo electrónico en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
     * siguiente vista del proceso de recuperar la cuenta en la -
     * aplicación móvil. */
    private void VistaCodigo(String correoDigitado) {
        Intent intentCodigo = new Intent(RecuperarPasswordActivity.this, CodigoRecuperacionActivity.class);

        intentCodigo.putExtra("Correo", correoDigitado);

        startActivity(intentCodigo);

        finish();
    }
}