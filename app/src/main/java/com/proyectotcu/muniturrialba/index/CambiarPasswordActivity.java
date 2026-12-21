package com.proyectotcu.muniturrialba.index;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.proyectotcu.muniturrialba.MainActivity;
import com.proyectotcu.muniturrialba.R;
import com.proyectotcu.muniturrialba.databinding.ActivityCambiarPasswordBinding;
import com.proyectotcu.muniturrialba.manejoAPI.ConexionAPI;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.ExtensionUsuarioEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.JWTEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.UsuarioEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.UsuarioInterface;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class CambiarPasswordActivity extends AppCompatActivity {

    //Variable para usar el ViewBinding de esta clase.
    private ActivityCambiarPasswordBinding cambiarPasswordBinding;

    //Interfaz que contiene los métodos de la entidad usuario.
    UsuarioInterface usuarioInterface;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        cambiarPasswordBinding = ActivityCambiarPasswordBinding.inflate(getLayoutInflater());
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(cambiarPasswordBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_CambiarPassword), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Sirve para que la aplicación siempre este en vertical:
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        cambiarPasswordBinding.btnCambiarPassword.setOnClickListener(v -> CambiarContraseña());

        //Esto sirve para detectar cuando el usuario(a) quiera regresarse hacia atrás:
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Intent intentRecuperarContra = new Intent(CambiarPasswordActivity.this, RecuperarPasswordActivity.class);

                startActivity(intentRecuperarContra);

                finish();
            }
        });
    }


    /* Metodo que sirve para cambiar la contraseña que coloca el usuario(a), -
     * esto para poder continuar con la recuperación de su cuenta respectivamente. */
    private void CambiarContraseña() {
        String contraseñaIngresada = cambiarPasswordBinding.edtxtCambiarNuevoPassword.getText().toString().trim();
        String contraseñaConfirmada = cambiarPasswordBinding.edtxtConfirmarNuevoPassword.getText().toString().trim();

        boolean respuestaValidación = ValidarContraseña(contraseñaIngresada, contraseñaConfirmada);
        if(respuestaValidación != false) {

            //Aqui se recupera el correo electrónico del usuario(a):
            Intent recuperarCorreo = getIntent();
            String correoRecorrido = recuperarCorreo.getStringExtra("Correo");

            //Aqui se realiza la conexión del API.
            usuarioInterface = ConexionAPI.Conexion_API(this, false);

            /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para actualizar la -
             * contraseña del usuario(a) desde el API. */
            ExtensionUsuarioEntitie extensionUsuarioEntitie = new ExtensionUsuarioEntitie(correoRecorrido,
                    contraseñaConfirmada);

            Call<Boolean> actualizarContraseña = usuarioInterface.actualizarContraseña(extensionUsuarioEntitie);

            actualizarContraseña.enqueue(new Callback<Boolean>() {
                @Override
                public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(CambiarPasswordActivity.this,
                                "¡La contraseña se cambio exitosamente!", Toast.LENGTH_SHORT).show();

                        IniciaSesion(correoRecorrido, contraseñaConfirmada);
                    } else {
                        try {
                            /* Esto permite leer el error del Body, de modo -
                             * que sirva en el debug. */
                            String error = response.errorBody().string();

                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CambiarPasswordActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero en este momento no se pudo cambiar la contraseña debido a que:" + error.replace('"', ' ') + "\n\nPor favor, corriga los datos e intentelo de nuevo.")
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
                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CambiarPasswordActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero no es posible cambiar la contraseña en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                     * Toast.makeText(CambiarPasswordActivity.this, t.getLocalizedMessage(),
                     * Toast.LENGTH_SHORT).show(); */
                    AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CambiarPasswordActivity.this);
                    construirAlerta.setIcon(R.drawable.icono_error);
                    construirAlerta.setMessage("Pero no es posible cambiar la contraseña en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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


    /* Este metodo sirve para validar la nueva contraseña -
     * que esta colocando el usuario(a) respectivamente. */
    private boolean ValidarContraseña(String contraseñaIngresada, String contraseñaConfirmada) {
        try {
            if (contraseñaIngresada.isEmpty() && contraseñaConfirmada.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CambiarPasswordActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo cambiar la contraseña debido a que todos los espacios están vacios." + "\n\nPor favor, ingrese todos los campos requeridos e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (contraseñaIngresada.isEmpty() || contraseñaIngresada.length() < 12) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CambiarPasswordActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo cambiar la contraseña debido a que la nueva contraseña se encuentra vacia o esta incorrecta." + "\n\nPor favor, ingrese la nueva contraseña e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (contraseñaConfirmada.isEmpty() || contraseñaConfirmada.length() < 12) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CambiarPasswordActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo cambiar la contraseña debido a que el espacio para confirmar la nueva contraseña se encuentra vacia o esta incorrecta." + "\n\nPor favor, ingrese la nueva contraseña e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (!contraseñaConfirmada.equals(contraseñaIngresada)) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CambiarPasswordActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo cambiar la contraseña debido a que ambas contraseñas estan incorrectas." + "\n\nPor favor, asegurese que sea la misma contraseña en ambos lados e intentelo de nuevo.")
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
            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CambiarPasswordActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible cambiar la contraseña en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});


            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
            return false;
        }
    }


    /* Metodo que sirve para realizar el inicio de sesión por parte del -
     * usuario(a) respectivamente. */
    private void IniciaSesion(String correo, String contraseña) {
        //Aqui se realiza la conexión del API.
        usuarioInterface = ConexionAPI.Conexion_API(this, false);

        /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para realizar el -
         * inicio de sesión desde el API. */
        UsuarioEntitie usuarioEntitie = new UsuarioEntitie(null, null, null,
                0, null, null, correo, contraseña,null, 0);

        Call<JWTEntitie> iniciarSesion = usuarioInterface.iniciarSesion(usuarioEntitie, true);

        iniciarSesion.enqueue(new Callback<JWTEntitie>() {
            @Override
            public void onResponse(Call<JWTEntitie> call, Response<JWTEntitie> response) {
                if (response.isSuccessful()) {
                    /* Aquí lo que se hace es guardar los tokens que nos brindo el API, -
                     * de modo que el usuario(a) pueda seguir usando la aplicación sin -
                     * ningún tipo de problema. */
                    String tokenAccesoRecibido = response.body().getTokenAcceso().toString().trim();
                    String tokenRefrescadoRecibido = response.body().getTokenRefrescado();

                    /* Aqui lo que hacemos es acceder al archivo XML que tiene como nombre: -
                     * "Archivo_Autenticacion", esto de forma privada. Y, si sucede que no -
                     * esta creado, entonces el sistema lo crearia automaticamente. */
                    SharedPreferences archivoXML = getSharedPreferences("Archivo_Autenticacion",
                            Context.MODE_PRIVATE);

                    /* Aqui lo que se esta haciendo es agregar dos textos llamados: "JWT_tokenAcceso" y -
                     * "JWT_tokenRefrescado", los cuales contendran aquellos tokens que se recibieron por -
                     * parte del API. Y luego de eso, se aplicarian dichos cambios y se guardaria en el -
                     * archivo XML respectivamente.
                     *
                     * Eso si, si resulta que el JWT_tokenRefrescado da un nulo, entonces no lo guardaria -
                     * en el archivo XML, ya que nos estaria indicando que el usuario(a) no quiere mantener -
                     * la sesión. */
                    archivoXML.edit().putString("JWT_tokenAcceso", tokenAccesoRecibido).apply();

                    if(tokenRefrescadoRecibido != null) {
                        archivoXML.edit().putString("JWT_tokenRefrescado", tokenRefrescadoRecibido.trim()).apply();
                    }

                    try {
                        /* Aqui lo que se esta haciendo es obtener el nombre y los apellidos del usuario(a), -
                         * dentro del token de acceso, y luego enviar dichos datos para mostrarlos en el menú -
                         * principal respectivamente. Además de colocar un verdadero en la variable: botonActivado, -
                         * esto para ingresar al menú principal en dado caso que el usuario(a) le haya dado al botón -
                         * de atrás y quite la aplicación. */
                        String[] partesToken = tokenAccesoRecibido.split("\\.");
                        String cuerpoToken = new String(Base64.decode(partesToken[1], Base64.URL_SAFE), StandardCharsets.UTF_8);
                        JSONObject json = new JSONObject(cuerpoToken);

                        String campoNombre = json.optString("nombre");
                        String campoApellido_1 = json.optString("primer_Apellido");
                        String campoApellido_2 = json.optString("segundo_Apellido");

                        MainActivity.botonActivado = true;
                        VistaMenu(campoNombre, campoApellido_1, campoApellido_2);

                    } catch (JSONException error) {
                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CambiarPasswordActivity.this);
                        construirAlerta.setIcon(R.drawable.icono_error);
                        construirAlerta.setMessage("Pero no es posible iniciar sesión en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                                .setTitle("¡Lo sentimos!");

                        construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {}});

                        AlertDialog ejecutarMensaje = construirAlerta.create();
                        ejecutarMensaje.show();
                    }
                } else {
                    try {
                        /* Esto permite leer el error del Body, de modo -
                         * que sirva en el debug. */
                        String error = response.errorBody().string();

                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CambiarPasswordActivity.this);
                        construirAlerta.setIcon(R.drawable.icono_error);
                        construirAlerta.setMessage("Pero en este momento no es posible iniciar sesión debido a que:" + error.replace('"', ' ') + "\n\nPor favor, corriga los datos e intentelo de nuevo.")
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
                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CambiarPasswordActivity.this);
                        construirAlerta.setIcon(R.drawable.icono_error);
                        construirAlerta.setMessage("Pero no es posible iniciar sesión en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
            public void onFailure(Call<JWTEntitie> call, Throwable t) {
                /* Sirve para ver en que fallo, el usuario(a) no lo debe ver:
                 * Toast.makeText(CambiarPasswordActivity.this, t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(CambiarPasswordActivity.this);
                construirAlerta.setIcon(R.drawable.icono_error);
                construirAlerta.setMessage("Pero no es posible iniciar sesión en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            }
        });
    }


    /* Este metodo sirve para poder enviar el usuario(a) hacia al -
     * menú principal de la aplicación móvil. */
    private void VistaMenu(String nombre, String apellido1, String apellido2) {
        Toast.makeText(CambiarPasswordActivity.this, "¡Bienvenido(a): " + nombre +
                " " + apellido1 + " " + apellido2 + "!", Toast.LENGTH_LONG).show();

        Intent intentMenu = new Intent(CambiarPasswordActivity.this, MenuPrincipalActivity.class);

        startActivity(intentMenu);

        /* NOTA: A diferencia del finish() que eliminaba una -
         * actividad, el Affinity sirve para eliminar todas -
         * las actividades que existen respectivamente. */
        finishAffinity();
    }
}