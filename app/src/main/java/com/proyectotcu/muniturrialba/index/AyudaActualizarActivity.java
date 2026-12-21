package com.proyectotcu.muniturrialba.index;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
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
import com.proyectotcu.muniturrialba.databinding.ActivityAyudaActualizarBinding;
import com.proyectotcu.muniturrialba.manejoAPI.ConexionAPI;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.FAQEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.FAQInterface;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class AyudaActualizarActivity extends AppCompatActivity {

    //Variable para usar el ViewBinding de esta clase.
    private ActivityAyudaActualizarBinding ayudaActualizarBinding;

    //Variables globales:
    String preguntaActualizada, respuestaActualizada, tipoPrioridadActualizada,
            preguntaRecorrido, respuestaRecorrido, tipoPrioridadRecorrido;

    //Interfaz que contiene los métodos de la entidad FAQ.
    FAQInterface faqInterface;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ayudaActualizarBinding = ActivityAyudaActualizarBinding.inflate(getLayoutInflater());
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(ayudaActualizarBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_AyudaActualizar), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ayudaActualizarBinding.imgFotoActualizarAyuda.setVisibility(GONE);
        ayudaActualizarBinding.txtMensajeActualizarAyuda.setVisibility(GONE);

        try {
            //Sirve para que la aplicación siempre este en vertical:
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

            /* Aqui lo que se hace es obtener todos los datos de esa pregunta y respuesta -
             * que selecciono el usuario(a), esto para mostrarlo en la pantalla respectivamente. */
            Intent recuperarFAQ = getIntent();
            preguntaRecorrido = recuperarFAQ.getStringExtra("Pregunta");
            respuestaRecorrido = recuperarFAQ.getStringExtra("Respuesta");
            tipoPrioridadRecorrido = recuperarFAQ.getStringExtra("Tipo_Prioridad");


            /* Aqui lo que se esta haciendo es obtener tanto el token de acceso como del token refrescado, -
             * esto porque se va a necesitar más adelante. */
            SharedPreferences archivoXML = getSharedPreferences("Archivo_Autenticacion", Context.MODE_PRIVATE);
            String tokenAccesoGuardado = archivoXML.getString("JWT_tokenAcceso", null);
            String tokenRefrescadoGuardado = archivoXML.getString("JWT_tokenRefrescado", null);


            /* Aqui lo que se esta haciendo es definir las propiedades necesarias para que pueda funcionar -
             * el spinner, el cual es el que contiene todos los tipos de prioridades. */
            ArrayAdapter<CharSequence> propiedadesSpinner = ArrayAdapter.createFromResource(this, R.array.listaTipo_Prioridades, R.layout.spinner_color);
            propiedadesSpinner.setDropDownViewResource(R.layout.spinner_opciones_color);
            ayudaActualizarBinding.spTipoPrioridadActualizar.setAdapter(propiedadesSpinner);


            /* Aqui lo que se hace es mostrar los datos que tiene la pregunta y respuesta que selecciono -
             * el usuario(a) respectivamente. */
            ayudaActualizarBinding.edtxtPreguntaActualizar.setText(preguntaRecorrido);
            ayudaActualizarBinding.edtxtRespuestaActualizar.setText(respuestaRecorrido);
            ayudaActualizarBinding.spTipoPrioridadActualizar.setSelection(propiedadesSpinner.getPosition(tipoPrioridadRecorrido));


            //Aqui se define el botón de actualizar y del spinner:
            ayudaActualizarBinding.btnActualizar.setOnClickListener(v -> {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(AyudaActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_actualizar);
                construirAlerta.setMessage("¿Esta completamente seguro(a) de actualizar esta pregunta?")
                        .setTitle("Actualizar FAQ.");

                construirAlerta.setPositiveButton("Si.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ActualizarFAQ(tokenAccesoGuardado, tokenRefrescadoGuardado);
                    }
                });

                construirAlerta.setNegativeButton("No.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Toast.makeText(AyudaActualizarActivity.this, "¡No se continuo con la actualización!", Toast.LENGTH_LONG).show();
                    }
                });

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            });

            ayudaActualizarBinding.spTipoPrioridadActualizar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    tipoPrioridadActualizada = parent.getItemAtPosition(position).toString();
                }
                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                    tipoPrioridadActualizada = null;
                }
            });

        } catch (Exception error) {
            ayudaActualizarBinding.txtTituloActualizarAyuda.setVisibility(GONE);
            ayudaActualizarBinding.txtInfoActualizarAyuda.setVisibility(GONE);
            ayudaActualizarBinding.edtxtPreguntaActualizar.setVisibility(GONE);
            ayudaActualizarBinding.edtxtRespuestaActualizar.setVisibility(GONE);
            ayudaActualizarBinding.spTipoPrioridadActualizar.setVisibility(GONE);
            ayudaActualizarBinding.btnActualizar.setVisibility(GONE);

            ayudaActualizarBinding.imgFotoActualizarAyuda.setVisibility(VISIBLE);
            ayudaActualizarBinding.txtMensajeActualizarAyuda.setVisibility(VISIBLE);
            ayudaActualizarBinding.imgFotoActualizarAyuda.setImageResource(R.drawable.icono_contenido_no_disponible);
            ayudaActualizarBinding.txtMensajeActualizarAyuda.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(AyudaActualizarActivity.this);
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
                Intent intentAyudaFAQ = new Intent(AyudaActualizarActivity.this, MenuPrincipalActivity.class);

                intentAyudaFAQ.putExtra("Seccion_A_Mostrar", "Ayuda");

                startActivity(intentAyudaFAQ);

                finish();
            }
        });
    }


    /* Metodo que sirve para actualizar una pregunta y respuesta dentro de la aplicación -
     * móvil respectivamente. */
    private void ActualizarFAQ(String tokenAcceso, String tokenRefrescado) {
        preguntaActualizada = ayudaActualizarBinding.edtxtPreguntaActualizar.getText().toString().trim();
        respuestaActualizada = ayudaActualizarBinding.edtxtRespuestaActualizar.getText().toString().trim();

        boolean respuestaValidacion = ValidarFAQs(preguntaActualizada, respuestaActualizada, tipoPrioridadActualizada);
        if(respuestaValidacion != false) {

            /* Aqui lo que se valida es si el usuario(a) puede usar o no el token refrescado, de -
             * forma que asi se pueda tener un buen manejo en cuanto al uso de los tokens, ya que -
             * como tal el que se debe de usar en primera instancia es el token de acceso. */
            if(AyudaFragment.ayudaPermitirTokenRefrescado == false) {
                faqInterface = ConexionAPI.Conexion_API_FAQ(this, false);

            } else {
                faqInterface = ConexionAPI.Conexion_API_FAQ(this, true);
            }

            /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para actualizar la pregunta -
             * y respuesta desde el API. */
            FAQEntitie faqEntitie = new FAQEntitie(preguntaActualizada, respuestaActualizada, tipoPrioridadActualizada);

            Call<Boolean> actualizarFAQ = faqInterface.actualizarFAQ(faqEntitie, preguntaRecorrido, tokenAcceso, tokenRefrescado);

            actualizarFAQ.enqueue(new Callback<Boolean>() {
                @Override
                public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(AyudaActualizarActivity.this,
                                "¡La pregunta y respuesta se actualizo exitosamente!", Toast.LENGTH_SHORT).show();

                        /* Se resetean las variables globales. Esto por temas de -
                         * buenas prácticas. */
                        preguntaActualizada = null;
                        respuestaActualizada = null;
                        tipoPrioridadActualizada = null;

                        preguntaRecorrido = null;
                        respuestaRecorrido = null;
                        tipoPrioridadRecorrido = null;

                        VistaRegreso();
                    } else {
                        try {
                            /* Esto permite leer el error del Body, de modo -
                             * que sirva en el debug. */
                            String error = response.errorBody().string();
                            int errorRaw = response.raw().code();

                            if(errorRaw == 401) {
                                AyudaFragment.ayudaPermitirTokenRefrescado = true;
                                error = " Se finalizo la sesión de su cuenta.";
                            }

                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(AyudaActualizarActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero en este momento no es posible actualizar la pregunta debido a que:" + error.replace('"', ' ') + "\n\nPor favor, intentelo de nuevo.")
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
                            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(AyudaActualizarActivity.this);
                            construirAlerta.setIcon(R.drawable.icono_error);
                            construirAlerta.setMessage("Pero no es posible actualizar la pregunta en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                     * Toast.makeText(AyudaActualizarActivity.this, t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                    AlertDialog.Builder construirAlerta = new AlertDialog.Builder(AyudaActualizarActivity.this);
                    construirAlerta.setIcon(R.drawable.icono_error);
                    construirAlerta.setMessage("Pero no es posible actualizar la pregunta en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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


    //Metodo que sirve para validar los datos de la pregunta y respuesta respectivamente.
    private boolean ValidarFAQs(String pregunta, String respuesta, String tipoPrioridad) {
        try {
            if (pregunta.equals(preguntaRecorrido) && respuesta.equals(respuestaRecorrido) && tipoPrioridad.equals(tipoPrioridadRecorrido)) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(AyudaActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar la pregunta debido a que están los mismos datos." + "\n\nPor favor, ingrese los nuevos cambios que desea para actualizar esta pregunta.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (pregunta.isEmpty() && respuesta.isEmpty() && tipoPrioridad.equals("Seleccione el tipo de prioridad:")) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(AyudaActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar la pregunta debido a que todos los espacios están vacios." + "\n\nPor favor, ingrese todos los campos requeridos e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            Pattern patronPreguntas = Pattern.compile("¿.*\\?");
            Matcher compararPregunta = patronPreguntas.matcher(pregunta);
            if (pregunta.isEmpty() || !compararPregunta.find()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(AyudaActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar la pregunta debido a que esta se encuentra vacia o esta incorrecta." + "\n\nPor favor, digite otra vez su pregunta e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (respuesta.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(AyudaActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar la pregunta debido a que la respuesta se encuentra vacia." + "\n\nPor favor, digite otra vez su respuesta e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (tipoPrioridad.isEmpty() || tipoPrioridad.equals("Seleccione el tipo de prioridad:")) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(AyudaActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar la pregunta debido a que el tipo de prioridad se encuentra vacia." + "\n\nPor favor, digite otra vez la prioridad que desea e intentelo de nuevo.")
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
            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(AyudaActualizarActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible actualizar la pregunta en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});


            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
            return false;
        }
    }


    /* Metodo que sirve para llevar el usuario(a) de regreso al fragmento de ayuda -
     * respectivamente. */
    private void VistaRegreso() {
        Intent intentAyudaFAQ = new Intent(AyudaActualizarActivity.this, MenuPrincipalActivity.class);

        intentAyudaFAQ.putExtra("Seccion_A_Mostrar", "Ayuda");

        startActivity(intentAyudaFAQ);

        finish();
    }
}