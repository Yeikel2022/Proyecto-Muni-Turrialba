package com.proyectotcu.muniturrialba.moduloAdministracionArchivos;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.method.ScrollingMovementMethod;
import android.util.Base64;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.proyectotcu.muniturrialba.R;
import com.proyectotcu.muniturrialba.databinding.ActivityArchivoRecienteActualizarBinding;
import com.proyectotcu.muniturrialba.manejoAPI.ConexionAPI;
import com.proyectotcu.muniturrialba.manejoAPI.entidadesAPI.RegistroArchivoEntitie;
import com.proyectotcu.muniturrialba.manejoAPI.interfacesAPI.RegistroArchivoInterface;
import com.proyectotcu.muniturrialba.moduloEmpleados.UsuarioEmpleadoActivity;

import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ArchivoRecienteActualizarActivity extends AppCompatActivity {

    //Variable para usar el ViewBinding de esta clase.
    private ActivityArchivoRecienteActualizarBinding archivoRecienteActualizarBinding;

    //Variables globales:
    String archivoRecorrido, nombreArchivoRecorrido, formatoArchivoRecorrido, fechaSubidaRecorrido, nombreDestinatarioRecorrido, primerApellidoDestinatarioRecorrido,
            segundoApellidoDestinatarioRecorrido, correoDestinatarioRecorrido, departamentoDestinatarioRecorrido, correoDestinatario_RespaldoRecorrido,
            archivoActualizada, nombreArchivoActualizada, formatoArchivoActualizada, nombreDestinatarioActualizada, primerApellidoDestinatarioActualizada,
            segundoApellidoDestinatarioActualizada, correoDestinatarioActualizada, departamentoDestinatarioActualizada, archivoNuevo;

    Boolean cambioArchivo;
    ActivityResultLauncher<Intent> launcher;
    Gson gson = new Gson();
    Type datosParseado = new TypeToken<String>(){}.getType();

    static String nombreArchivoDestinatarioRespaldo, formatoArchivoDestinatarioRespaldo, fechaSubidaDestinatarioRespaldo, nombreDestinatarioRespaldo,
            primerApellidoDestinatarioRespaldo,segundoApellidoDestinatarioRespaldo, correoDestinatarioRespaldo, departamentoDestinatarioRespaldo;
    static String archivoAntiguo, nombreArchivoAntiguo, formatoArchivoAntiguo, nombreUsuarioAntiguo, primerApellidoAntiguo,segundoApellidoAntiguo,
            correoAntiguo, departamentoAntiguo;
    static String archivo, nombreArchivo, formatoArchivo;
    static int puntoTipoArchivo;

    public static Boolean autorizacionArchivoActualizar = false;
    public static Boolean segundaAutorizacion_ArchivoActualizar = false;


    //Interfaz que contiene los métodos de la entidad archivo.
    RegistroArchivoInterface registroArchivoInterface;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        archivoRecienteActualizarBinding = ActivityArchivoRecienteActualizarBinding.inflate(getLayoutInflater());
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(archivoRecienteActualizarBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_ArchivoReciente_Actualizar), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        archivoRecienteActualizarBinding.imgFotoActualizarArchivoReciente.setVisibility(GONE);
        archivoRecienteActualizarBinding.txtMensajeActualizarArchivoReciente.setVisibility(GONE);

        try {
            //Sirve para que la aplicación siempre este en vertical:
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

            /* Aqui lo que se esta haciendo es obtener tanto el token de acceso como del token refrescado, -
             * esto porque se va a necesitar más adelante. Asimismo, el token de acceso se utilizaria para -
             * obtener toda la información que trae del usuario(a), como son: el nombre, los apellidos, el -
             * correo electrónico y el departamento respectivamente. */
            SharedPreferences archivoXML = getSharedPreferences("Archivo_Autenticacion", Context.MODE_PRIVATE);
            String tokenAccesoGuardado = archivoXML.getString("JWT_tokenAcceso", null);
            String tokenRefrescadoGuardado = archivoXML.getString("JWT_tokenRefrescado", null);

            String[] partesToken = tokenAccesoGuardado.split("\\.");
            String cuerpoToken = new String(Base64.decode(partesToken[1], Base64.URL_SAFE), StandardCharsets.UTF_8);
            JSONObject json = new JSONObject(cuerpoToken);

            String campoNombreOriginario = json.optString("nombre");
            String campoPrimerApellidoOriginario = json.optString("primer_Apellido");
            String campoSegundoApellidoOriginario = json.optString("segundo_Apellido");
            String campoCorreoOriginario = json.optString("correo");
            String campoDepartamentoOriginario = json.optString("departamento");


            /* Aqui lo que se hace es mostrar los datos que tiene el registro de archivo que fue seleccionado -
             * anteriormente. */
            Intent recuperarArchivoReciente = getIntent();
            archivoRecorrido = recuperarArchivoReciente.getStringExtra("archivo_Destinatario");
            nombreArchivoRecorrido = recuperarArchivoReciente.getStringExtra("nombreArchivo_Destinatario");
            formatoArchivoRecorrido = recuperarArchivoReciente.getStringExtra("formatoArchivo_Destinatario");
            fechaSubidaRecorrido = recuperarArchivoReciente.getStringExtra("fechaSubida_Destinatario");

            nombreDestinatarioRecorrido = recuperarArchivoReciente.getStringExtra("nombre_Destinatario");
            primerApellidoDestinatarioRecorrido = recuperarArchivoReciente.getStringExtra("primerApellido_Destinatario");
            segundoApellidoDestinatarioRecorrido = recuperarArchivoReciente.getStringExtra("segundoApellido_Destinatario");

            correoDestinatarioRecorrido = recuperarArchivoReciente.getStringExtra("correoElectronico_Destinatario");
            departamentoDestinatarioRecorrido = recuperarArchivoReciente.getStringExtra("departamento_Destinatario");


            /* Aqui lo que se hace es obtener el correo original que el usuario(a) habia traido previamente, esto para poderlo -
             * enviar al API y que este sepa cual registro es el que se esta actualizando, porque si no, entonces no se podria -
             * ejecutar bien la actualización de dicho registro que se selecciono anteriormente.
             *
             * Además, también se esta validando si la variable: "correoDestinatario_RespaldoRecorrido" es distinto a nulo, y -
             * si lo es, entonces se obtendrian los datos originales que están relacionados al archivo que habia sido seleccionado -
             * anteriormente, lo cual, indicaria que el usuario originario(a) no selecciono un nuevo archivo respectivamente. */
            correoDestinatario_RespaldoRecorrido = recuperarArchivoReciente.getStringExtra("correoElectronico_Destinatario_Respaldo");
            if(correoDestinatario_RespaldoRecorrido != null) {
                nombreArchivoDestinatarioRespaldo = gson.toJson(nombreArchivoRecorrido);
                formatoArchivoDestinatarioRespaldo = gson.toJson(formatoArchivoRecorrido);
                fechaSubidaDestinatarioRespaldo = gson.toJson(fechaSubidaRecorrido);

                nombreDestinatarioRespaldo = gson.toJson(nombreDestinatarioRecorrido);
                primerApellidoDestinatarioRespaldo = gson.toJson(primerApellidoDestinatarioRecorrido);
                segundoApellidoDestinatarioRespaldo = gson.toJson(segundoApellidoDestinatarioRecorrido);

                departamentoDestinatarioRespaldo = gson.toJson(departamentoDestinatarioRecorrido);
                correoDestinatarioRespaldo = gson.toJson(correoDestinatario_RespaldoRecorrido);
            }

            /* Aqui lo que se hace es obtener los datos originales del archivo que habia sido seleccionado -
             * previamente (osea, cuando le dio en el botón de: "Seleccionar Archivo"), lo cual indicaria -
             * que el usuario originario(a) no selecciono un nuevo archivo respectivamente. */
            if(segundaAutorizacion_ArchivoActualizar != false) {
                archivoRecorrido = gson.fromJson(archivoAntiguo, datosParseado);
                nombreArchivoRecorrido = gson.fromJson(nombreArchivoAntiguo, datosParseado);
                formatoArchivoRecorrido = gson.fromJson(formatoArchivoAntiguo, datosParseado);
            }

            /* Aqui lo que se hace es obtener los datos originales que están relacionados al usuario destinatario(a), lo cual, -
             * indicaria que el usuario originario(a) no selecciono un nuevo destinatario(a) respectivamente. */
            if(autorizacionArchivoActualizar != false) {
                nombreDestinatarioRecorrido = gson.fromJson(nombreUsuarioAntiguo, datosParseado);
                primerApellidoDestinatarioRecorrido = gson.fromJson(primerApellidoAntiguo, datosParseado);
                segundoApellidoDestinatarioRecorrido = gson.fromJson(segundoApellidoAntiguo, datosParseado);

                correoDestinatarioRecorrido = gson.fromJson(correoAntiguo, datosParseado);
                departamentoDestinatarioRecorrido = gson.fromJson(departamentoAntiguo, datosParseado);
            }

            /* Aqui lo que se hace es obtener el nuevo archivo que selecciono el usuario originario(a), esto para poder compartirlo -
             * al usuario destinario(a) respectivamente. */
            launcher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if(result.getResultCode() == Activity.RESULT_OK) {
                    Intent datos = result.getData();

                    //Se resetean estas variables para evitar posibles enredos. Además de ser una buena práctica.
                    archivo = null;
                    nombreArchivo = null;
                    formatoArchivo = null;
                    puntoTipoArchivo = 0;

                    /* Aqui lo que se esta haciendo es validar si los datos del archivo seleccionado son -
                     * distintos a nulo, si resulta que si, entonces se tomaria el uri de ese archivo y -
                     * se obtendria tanto su nombre, como de su tipo de formato y uri respectivamente. */
                    if(datos != null) {
                        Uri uriArchivoSeleccionado = datos.getData();
                        Cursor cursor = getContentResolver().query(uriArchivoSeleccionado, null, null, null, null);

                        if(cursor != null && cursor.moveToFirst()) {
                            int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                            nombreArchivo = cursor.getString(index);
                            cursor.close();

                            puntoTipoArchivo = nombreArchivo.lastIndexOf(".");
                            if(puntoTipoArchivo != -1) {
                                formatoArchivo = nombreArchivo.substring(puntoTipoArchivo + 1).toUpperCase();
                            }

                            /* Aqui lo que se hace es darles el permiso de lectura de forma manual, ya que esto evita un error -
                             * cuando se ejecuta la actualización del archivo. Además de guardar ese mismo archivo seleccionado -
                             * por si el usuario(a) desea agregar un nuevo destinatario(a) y así evitar que se pierda dicho -
                             * archivo seleccionado. */
                            getContentResolver().takePersistableUriPermission(uriArchivoSeleccionado, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            archivo = gson.toJson(uriArchivoSeleccionado.toString());
                            cambioArchivo = true;

                            //Aqui lo que se hace es mostrar los datos del archivo seleccionado respectivamente.
                            archivoRecienteActualizarBinding.txtArchivoActualizarArchivoReciente.setText(uriArchivoSeleccionado.toString());
                            archivoRecienteActualizarBinding.txtNombreArchivoActualizarArchivoReciente.setText(nombreArchivo.substring(0, puntoTipoArchivo));
                            archivoRecienteActualizarBinding.txtFormatoArchivoActualizarArchivoReciente.setText(formatoArchivo);
                        }
                    }
                }
            });

            /* Aqui lo que se esta haciendo es colocarle la capacidad de mover el texto hacia la derecha y hacia la izquierda -
             * respectivamente. */
            archivoRecienteActualizarBinding.txtArchivoActualizarArchivoReciente.setMovementMethod(new ScrollingMovementMethod());
            archivoRecienteActualizarBinding.txtNombreArchivoActualizarArchivoReciente.setMovementMethod(new ScrollingMovementMethod());
            archivoRecienteActualizarBinding.txtArchivoActualizarArchivoReciente.setLongClickable(false);
            archivoRecienteActualizarBinding.txtNombreArchivoActualizarArchivoReciente.setLongClickable(false);

            /* Aqui lo que se hace es obtener el archivo original que el usuario(a) habia seleccionado previamente, esto tanto su nombre como -
             * de su tipo de formato y uri. Esto debido a que cuando el usuario(a), indepedientemente seleccionaba o no un usuario destinatario(a), -
             * la información de ese archivo desaparecia. Por lo que se coloco esta validación para recuperar dicha información respectivamente.
             *
             * Ahora, si resulta que es nulo, quiere decir que el usuario(a) no ha seleccionado todavia ningún archivo, lo que quiere decir que -
             * recien esta entrando en la clase de: "ArchivoRecienteActualizarActivity", por lo que se mostraria la información de ese registro -
             * que el usuario originario(a) seleccciono para actualizarlo. */
            if (archivo != null) {
                Uri uriArchivoSeleccionado = Uri.parse(gson.fromJson(archivo, datosParseado));
                cambioArchivo = true;

                archivoRecienteActualizarBinding.txtArchivoActualizarArchivoReciente.setText(uriArchivoSeleccionado.toString());
                archivoRecienteActualizarBinding.txtNombreArchivoActualizarArchivoReciente.setText(nombreArchivo.substring(0, puntoTipoArchivo));
                archivoRecienteActualizarBinding.txtFormatoArchivoActualizarArchivoReciente.setText(formatoArchivo);

            } else {
                cambioArchivo = false;

                archivoRecienteActualizarBinding.txtArchivoActualizarArchivoReciente.setText(archivoRecorrido);
                archivoRecienteActualizarBinding.txtNombreArchivoActualizarArchivoReciente.setText(nombreArchivoRecorrido);
                archivoRecienteActualizarBinding.txtFormatoArchivoActualizarArchivoReciente.setText(formatoArchivoRecorrido);
            }


            /* Aqui lo que se hace es colocar la información del usuario originario y destinatario(a) en sus respectivos -
             * campos. */
            archivoRecienteActualizarBinding.txtNombreUsuarioDestinatarioActualizarArchivoReciente.setText(nombreDestinatarioRecorrido);
            archivoRecienteActualizarBinding.txtApellido1UsuarioDestinatarioActualizarArchivoReciente.setText(primerApellidoDestinatarioRecorrido);
            archivoRecienteActualizarBinding.txtApellido2UsuarioDestinatarioActualizarArchivoReciente.setText(segundoApellidoDestinatarioRecorrido);
            archivoRecienteActualizarBinding.txtCorreoUsuarioDestinatarioActualizarArchivoReciente.setText(correoDestinatarioRecorrido);
            archivoRecienteActualizarBinding.txtDepartamentoUsuarioDestinatarioActualizarArchivoReciente.setText(departamentoDestinatarioRecorrido);


            //Aqui se define los botones de seleccionar un destinatario(a), un archivo y actualizar respectivamente:
            archivoRecienteActualizarBinding.btnSeleccionarUsuarioDestinatarioActualizarArchivoReciente.setOnClickListener(v -> VistaActualizarDestinario(archivoRecorrido, nombreArchivoRecorrido,
                    formatoArchivoRecorrido, nombreDestinatarioRecorrido, primerApellidoDestinatarioRecorrido, segundoApellidoDestinatarioRecorrido, correoDestinatarioRecorrido, departamentoDestinatarioRecorrido));

            archivoRecienteActualizarBinding.btnSeleccionarArchivoActualizarArchivoReciente.setOnClickListener(v -> VistaActualizarArchivo());
            archivoRecienteActualizarBinding.btnActualizarArchivoReciente.setOnClickListener(v -> {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_actualizar);
                construirAlerta.setMessage("¿Esta completamente seguro(a) de actualizar este registro de archivo respectivamente?")
                        .setTitle("Actualizar Registro Archivo.");

                construirAlerta.setPositiveButton("Si.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ActualizarRegistroArchivo(tokenAccesoGuardado, tokenRefrescadoGuardado, campoNombreOriginario, campoPrimerApellidoOriginario,
                                campoSegundoApellidoOriginario, campoCorreoOriginario, campoDepartamentoOriginario);
                    }
                });

                construirAlerta.setNegativeButton("No.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Toast.makeText(ArchivoRecienteActualizarActivity.this, "¡No se continuo con la actualización!", Toast.LENGTH_LONG).show();
                    }
                });

                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
            });

        } catch (Exception error) {
            archivoRecienteActualizarBinding.txtTituloActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtArchivoActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtNombreArchivoActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtFormatoArchivoActualizarArchivoReciente.setVisibility(GONE);

            archivoRecienteActualizarBinding.txtTituloUsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtNombreUsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtApellido1UsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtApellido2UsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);

            archivoRecienteActualizarBinding.txtCorreoUsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtDepartamentoUsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);

            archivoRecienteActualizarBinding.btnSeleccionarUsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.btnSeleccionarArchivoActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.btnActualizarArchivoReciente.setVisibility(GONE);

            archivoRecienteActualizarBinding.imgFotoActualizarArchivoReciente.setVisibility(VISIBLE);
            archivoRecienteActualizarBinding.txtMensajeActualizarArchivoReciente.setVisibility(VISIBLE);

            archivoRecienteActualizarBinding.imgFotoActualizarArchivoReciente.setImageResource(R.drawable.icono_contenido_no_disponible);
            archivoRecienteActualizarBinding.txtMensajeActualizarArchivoReciente.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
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
                /* Se resetean estas variables para evitar posibles enredos, y también porque es -
                 * una buena práctica. */
                archivo = null;
                nombreArchivo = null;
                formatoArchivo = null;

                puntoTipoArchivo = 0;
                autorizacionArchivoActualizar = false;
                segundaAutorizacion_ArchivoActualizar = false;

                archivoAntiguo = null;
                nombreArchivoAntiguo = null;
                formatoArchivoAntiguo = null;

                nombreUsuarioAntiguo = null;
                primerApellidoAntiguo = null;
                segundoApellidoAntiguo = null;

                correoAntiguo = null;
                departamentoAntiguo = null;

                nombreArchivoDestinatarioRespaldo = null;
                formatoArchivoDestinatarioRespaldo = null;
                fechaSubidaDestinatarioRespaldo = null;

                nombreDestinatarioRespaldo = null;
                primerApellidoDestinatarioRespaldo = null;
                segundoApellidoDestinatarioRespaldo = null;

                correoDestinatarioRespaldo = null;
                departamentoDestinatarioRespaldo = null;

                Intent intentRegreso = new Intent(ArchivoRecienteActualizarActivity.this, AdministracionArchivosActivity.class);

                startActivity(intentRegreso);

                finish();
            }
        });
    }


    /* Metodo que sirve para actualizar un registro de archivo dentro de la aplicación -
     * móvil respectivamente. */
    private void ActualizarRegistroArchivo(String tokenAcceso, String tokenRefrescado, String nombreOriginario, String primerApellidoOriginario,
                                           String segundoApellidoOriginario, String correoOriginario, String departamentoOriginario) {
        try {
            archivoActualizada = archivoRecienteActualizarBinding.txtArchivoActualizarArchivoReciente.getText().toString().trim();
            nombreArchivoActualizada = archivoRecienteActualizarBinding.txtNombreArchivoActualizarArchivoReciente.getText().toString().trim();
            formatoArchivoActualizada = archivoRecienteActualizarBinding.txtFormatoArchivoActualizarArchivoReciente.getText().toString().trim();

            nombreDestinatarioActualizada = archivoRecienteActualizarBinding.txtNombreUsuarioDestinatarioActualizarArchivoReciente.getText().toString().trim();
            primerApellidoDestinatarioActualizada = archivoRecienteActualizarBinding.txtApellido1UsuarioDestinatarioActualizarArchivoReciente.getText().toString().trim();
            segundoApellidoDestinatarioActualizada = archivoRecienteActualizarBinding.txtApellido2UsuarioDestinatarioActualizarArchivoReciente.getText().toString().trim();

            correoDestinatarioActualizada = archivoRecienteActualizarBinding.txtCorreoUsuarioDestinatarioActualizarArchivoReciente.getText().toString().trim();
            departamentoDestinatarioActualizada = archivoRecienteActualizarBinding.txtDepartamentoUsuarioDestinatarioActualizarArchivoReciente.getText().toString().trim();

            String fechaSubidaDestinatarioAntiguo = gson.fromJson(fechaSubidaDestinatarioRespaldo, datosParseado);
            String correoDestinatarioAntiguo = gson.fromJson(correoDestinatarioRespaldo, datosParseado);

            boolean respuestaValidacion = ValidarRegistroArchivo(cambioArchivo, archivoActualizada, nombreArchivoActualizada, formatoArchivoActualizada, nombreOriginario, primerApellidoOriginario,
                    segundoApellidoOriginario, correoOriginario, departamentoOriginario, nombreDestinatarioActualizada, primerApellidoDestinatarioActualizada, segundoApellidoDestinatarioActualizada,
                    correoDestinatarioActualizada, departamentoDestinatarioActualizada);

            if(respuestaValidacion != false) {

                /* Aqui lo que se esta haciendo es validar si el usuario(a) cambio el archivo que habia seleccionado -
                 * por uno nuevo, y si no, entonces mantendra el archivo para la actualización, esto se hace para -
                 * evitar que de un error en dado caso que el usuario(a) no haya cambiado el archivo respectivamente. */
                if(cambioArchivo != false) {

                    /* Aqui lo que se esta haciendo es leer el archivo que fue seleccionado, pasar los bytes de ese archivo en una -
                     * variable de tipo: "ByteArrayOutputStream" y luego guardarlos en una lista llamada: "datosArchivo", esto para -
                     * poderlo codificar en una base 64 y así evitar perder dichos bytes que pertenecen a ese archivo. */
                    InputStream lectorDatos = getContentResolver().openInputStream(Uri.parse(archivoActualizada));
                    ByteArrayOutputStream cajita = new ByteArrayOutputStream();

                    int datosLeidos;
                    byte[] memoriaTemporal = new byte[4096];
                    while((datosLeidos = lectorDatos.read(memoriaTemporal, 0, memoriaTemporal.length)) != -1) {
                        cajita.write(memoriaTemporal, 0, datosLeidos);
                    }

                    byte[] datosArchivo = cajita.toByteArray();
                    lectorDatos.close();

                    archivoNuevo = Base64.encodeToString(datosArchivo, Base64.DEFAULT);

                } else {
                    archivoNuevo = archivoActualizada;
                }

                /* Aqui lo que se valida es si el usuario(a) puede usar o no el token refrescado, de -
                 * forma que asi se pueda tener un buen manejo en cuanto al uso de los tokens, ya que -
                 * como tal el que se debe de usar en primera instancia es el token de acceso. */
                if(ArchivoRecienteFragment.archivoPermitirTokenRefrescado == false) {
                    registroArchivoInterface = ConexionAPI.Conexion_API_Archivo(this, false);

                } else {
                    registroArchivoInterface = ConexionAPI.Conexion_API_Archivo(this, true);
                }

                /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para actualizar el registro de -
                 * archivo desde el API. */
                RegistroArchivoEntitie registroArchivoEntitie = new RegistroArchivoEntitie(archivoNuevo, nombreArchivoActualizada, formatoArchivoActualizada, fechaSubidaDestinatarioAntiguo,
                        nombreOriginario, primerApellidoOriginario, segundoApellidoOriginario, correoOriginario, departamentoOriginario, nombreDestinatarioActualizada,
                        primerApellidoDestinatarioActualizada, segundoApellidoDestinatarioActualizada, correoDestinatarioActualizada, departamentoDestinatarioActualizada,
                        null);

                Call<Boolean> actualizarRegistroArchivo = registroArchivoInterface.actualizarRegistroArchivo(registroArchivoEntitie, correoDestinatarioAntiguo, tokenAcceso, tokenRefrescado);

                actualizarRegistroArchivo.enqueue(new Callback<Boolean>() {
                    @Override
                    public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(ArchivoRecienteActualizarActivity.this,
                                    "¡El registro del archivo se actualizo exitosamente!", Toast.LENGTH_SHORT).show();

                            /* Se resetean las variables globales. Esto por temas de -
                             * buenas prácticas. */
                            archivoRecorrido = null;
                            nombreArchivoRecorrido = null;
                            formatoArchivoRecorrido = null;
                            fechaSubidaRecorrido = null;

                            nombreDestinatarioRecorrido = null;
                            primerApellidoDestinatarioRecorrido = null;
                            segundoApellidoDestinatarioRecorrido = null;
                            correoDestinatarioRecorrido = null;
                            departamentoDestinatarioRecorrido = null;

                            archivoActualizada = null;
                            nombreArchivoActualizada = null;
                            formatoArchivoActualizada = null;

                            nombreDestinatarioActualizada = null;
                            primerApellidoDestinatarioActualizada = null;
                            segundoApellidoDestinatarioActualizada = null;
                            correoDestinatarioActualizada = null;
                            departamentoDestinatarioActualizada = null;

                            archivo = null;
                            nombreArchivo = null;
                            formatoArchivo = null;

                            puntoTipoArchivo = 0;
                            autorizacionArchivoActualizar = false;
                            segundaAutorizacion_ArchivoActualizar = false;

                            archivoAntiguo = null;
                            nombreArchivoAntiguo = null;
                            formatoArchivoAntiguo = null;

                            nombreUsuarioAntiguo = null;
                            primerApellidoAntiguo = null;
                            segundoApellidoAntiguo = null;

                            correoAntiguo = null;
                            departamentoAntiguo = null;

                            nombreArchivoDestinatarioRespaldo = null;
                            formatoArchivoDestinatarioRespaldo = null;
                            fechaSubidaDestinatarioRespaldo = null;

                            nombreDestinatarioRespaldo = null;
                            primerApellidoDestinatarioRespaldo = null;
                            segundoApellidoDestinatarioRespaldo = null;

                            correoDestinatarioRespaldo = null;
                            departamentoDestinatarioRespaldo = null;

                            VistaRegreso();
                        } else {
                            try {
                                /* Esto permite leer el error del Body, de modo -
                                 * que sirva en el debug. */
                                String error = response.errorBody().string();
                                int errorRaw = response.raw().code();

                                if(errorRaw == 401) {
                                    ArchivoRecienteFragment.archivoPermitirTokenRefrescado = true;
                                    error = " Se finalizo la sesión de su cuenta.";
                                }

                                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
                                construirAlerta.setIcon(R.drawable.icono_error);
                                construirAlerta.setMessage("Pero en este momento no es posible actualizar el registro del archivo debido a que:" + error.replace('"', ' ') + "\n\nPor favor, intentelo de nuevo.")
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
                                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
                                construirAlerta.setIcon(R.drawable.icono_error);
                                construirAlerta.setMessage("Pero no es posible actualizar el registro del archivo en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                         * Toast.makeText(ArchivoRecienteActualizarActivity.this, t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
                        construirAlerta.setIcon(R.drawable.icono_error);
                        construirAlerta.setMessage("Pero no es posible actualizar el registro del archivo en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                                .setTitle("¡Lo sentimos!");

                        construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {}});

                        AlertDialog ejecutarMensaje = construirAlerta.create();
                        ejecutarMensaje.show();
                    }
                });
            }

        } catch (Exception error) {
            archivoRecienteActualizarBinding.txtTituloActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtArchivoActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtNombreArchivoActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtFormatoArchivoActualizarArchivoReciente.setVisibility(GONE);

            archivoRecienteActualizarBinding.txtTituloUsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtNombreUsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtApellido1UsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtApellido2UsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);

            archivoRecienteActualizarBinding.txtCorreoUsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtDepartamentoUsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);

            archivoRecienteActualizarBinding.btnSeleccionarUsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.btnSeleccionarArchivoActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.btnActualizarArchivoReciente.setVisibility(GONE);

            archivoRecienteActualizarBinding.imgFotoActualizarArchivoReciente.setVisibility(VISIBLE);
            archivoRecienteActualizarBinding.txtMensajeActualizarArchivoReciente.setVisibility(VISIBLE);

            archivoRecienteActualizarBinding.imgFotoActualizarArchivoReciente.setImageResource(R.drawable.icono_contenido_no_disponible);
            archivoRecienteActualizarBinding.txtMensajeActualizarArchivoReciente.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible actualizar el registro del archivo en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }


    //Metodo que sirve para validar los datos del registro de archivo respectivamente.
    private boolean ValidarRegistroArchivo(boolean archivoCambio, String archivo, String nombreArchivo, String formatoArchivo, String nombreOriginario, String primerApellidoOriginario,
                                           String segundoApellidoOriginario, String correoOriginario, String departamentoOriginario, String nombreDestinatario,
                                           String primerApellidoDestinatario, String segundoApellidoDestinatario, String correoDestinatario, String departamentoDestinatario) {
        try {
            String nombreArchivo_DestinatarioAntiguo = gson.fromJson(nombreArchivoDestinatarioRespaldo, datosParseado);
            String formatoArchivo_DestinatarioAntiguo = gson.fromJson(formatoArchivoDestinatarioRespaldo, datosParseado);

            String nombre_DestinatarioAntiguo = gson.fromJson(nombreDestinatarioRespaldo, datosParseado);
            String primerApellido_DestinatarioAntiguo = gson.fromJson(primerApellidoDestinatarioRespaldo, datosParseado);
            String segundoApellido_DestinatarioAntiguo = gson.fromJson(segundoApellidoDestinatarioRespaldo, datosParseado);

            String departamento_DestinatarioAntiguo = gson.fromJson(departamentoDestinatarioRespaldo, datosParseado);
            String correo_DestinatarioAntiguo = gson.fromJson(correoDestinatarioRespaldo, datosParseado);

            if (archivoCambio != true && Objects.equals(nombreArchivo, nombreArchivo_DestinatarioAntiguo) && Objects.equals(formatoArchivo, formatoArchivo_DestinatarioAntiguo) &&
                    Objects.equals(nombreDestinatario, nombre_DestinatarioAntiguo) && Objects.equals(primerApellidoDestinatario, primerApellido_DestinatarioAntiguo) && Objects.equals(segundoApellidoDestinatario, segundoApellido_DestinatarioAntiguo) &&
                    Objects.equals(correoDestinatario, correo_DestinatarioAntiguo) && Objects.equals(departamentoDestinatario, departamento_DestinatarioAntiguo)) {

                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el registro del archivo debido a que están los mismos datos." + "\n\nPor favor, ingrese los nuevos cambios que desea e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (archivo.isEmpty() && nombreArchivo.isEmpty() && formatoArchivo.isEmpty() && nombreDestinatario.isEmpty() && primerApellidoDestinatario.isEmpty() &&
                    segundoApellidoDestinatario.isEmpty() && correoDestinatario.isEmpty() && departamentoDestinatario.isEmpty()) {

                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el registro del archivo debido a que todos los espacios están vacios." + "\n\nPor favor, ingrese todos los campos requeridos e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (Objects.equals(nombreOriginario, nombreDestinatario) && Objects.equals(primerApellidoOriginario, primerApellidoDestinatario) &&
                    Objects.equals(segundoApellidoOriginario, segundoApellidoDestinatario) && Objects.equals(correoOriginario, correoDestinatario) &&
                    Objects.equals(departamentoOriginario, departamentoDestinatario)) {

                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el registro del archivo debido a que selecciono el mismo usuario originario(a)." + "\n\nPor favor, digite otra vez otro usuario destinatario(a) e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (archivo.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el registro del archivo debido a que el archivo que se necesita se encuentra vacio." + "\n\nPor favor, digite otra vez el archivo e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (nombreArchivo.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el registro del archivo debido a que el nombre del archivo que se necesita se encuentra vacio." + "\n\nPor favor, digite otra vez el nombre del archivo e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (formatoArchivo.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el registro del archivo debido a que el formato del archivo que se necesita se encuentra vacio." + "\n\nPor favor, digite otra vez el formato del archivo e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (nombreDestinatario.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el registro del archivo debido a que el nombre del usuario destinatario(a) que se necesita se encuentra vacio." + "\n\nPor favor, digite otra vez el nombre del usuario destinatario(a) e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (primerApellidoDestinatario.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el registro del archivo debido a que el primer apellido del usuario destinatario(a) que se necesita se encuentra vacio." + "\n\nPor favor, digite otra vez el primer apellido del usuario destinatario(a) e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (segundoApellidoDestinatario.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el registro del archivo debido a que el segundo apellido del usuario destinatario(a) se encuentra vacio." + "\n\nPor favor, digite otra vez el segundo apellido del usuario destinatario(a) e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (correoDestinatario.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el registro del archivo debido a que el correo electrónico del usuario destinatario(a) se encuentra vacio." + "\n\nPor favor, digite otra vez el correo electrónico del usuario destinatario(a) e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (departamentoDestinatario.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo actualizar el registro del archivo debido a que el departamento del usuario destinatario(a) se encuentra vacio." + "\n\nPor favor, digite otra vez el departamento del usuario destinatario(a) e intentelo de nuevo.")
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
            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible actualizar el registro del archivo en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});


            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
            return false;
        }
    }


    //Metodo que sirve para cambiar el usuario destinatario(a) que está actualmente por uno nuevo respectivamente.
    private void VistaActualizarDestinario(String archivoActual, String nombreArchivoActual, String formatoArchivoActual, String nombreActual,
                                           String primerApellidoActual, String segundoApellidoActual, String correoActual, String departamentoActual) {

        /* Se resetean estas variables para evitar posibles enredos, y también porque es -
         * una buena práctica. */
        archivoAntiguo = null;
        nombreArchivoAntiguo = null;
        formatoArchivoAntiguo = null;

        nombreUsuarioAntiguo = null;
        primerApellidoAntiguo = null;
        segundoApellidoAntiguo = null;

        correoAntiguo = null;
        departamentoAntiguo = null;

        autorizacionArchivoActualizar = false;
        segundaAutorizacion_ArchivoActualizar = false;

        /* Aqui lo que se hace es validar si tanto los datos del archivo como del usuario destinatario(a) son -
         * distintos a nulo, si es así, entonces se guardarian en unas variables globales para tenerlos ahi -
         * temporalmente, esto en dado caso que el usuario originario(a) quiera cambiar el destinatario(a) -
         * que está actualmente por uno nuevo. */
        if(archivoActual != null && nombreArchivoActual != null && formatoArchivoActual != null) {
            archivoAntiguo = gson.toJson(archivoActual);
            nombreArchivoAntiguo = gson.toJson(nombreArchivoActual);
            formatoArchivoAntiguo = gson.toJson(formatoArchivoActual);
        }

        if(nombreActual != null && primerApellidoActual != null && segundoApellidoActual != null && correoActual != null && departamentoActual != null) {
            nombreUsuarioAntiguo = gson.toJson(nombreActual);
            primerApellidoAntiguo = gson.toJson(primerApellidoActual);
            segundoApellidoAntiguo = gson.toJson(segundoApellidoActual);

            correoAntiguo = gson.toJson(correoActual);
            departamentoAntiguo = gson.toJson(departamentoActual);
        }

        Intent intentUsuarioEmpleado = new Intent(ArchivoRecienteActualizarActivity.this, UsuarioEmpleadoActivity.class);
        intentUsuarioEmpleado.putExtra("Tipo_De_Accion", "Actualizar_ArchivoReciente");
        intentUsuarioEmpleado.putExtra("Regresar", "ArchivoRecienteActualizar");

        startActivity(intentUsuarioEmpleado);

        finish();
    }


    //Metodo que sirve para cambiar el archivo actual por uno nuevo respectivamente.
    private void VistaActualizarArchivo() {
        try {
            Intent intentSeleccionarArchivo = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intentSeleccionarArchivo.setType("application/pdf");
            intentSeleccionarArchivo.addCategory(Intent.CATEGORY_OPENABLE);

            launcher.launch(intentSeleccionarArchivo);

        } catch (Exception error) {
            archivoRecienteActualizarBinding.txtTituloActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtArchivoActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtNombreArchivoActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtFormatoArchivoActualizarArchivoReciente.setVisibility(GONE);

            archivoRecienteActualizarBinding.txtTituloUsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtNombreUsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtApellido1UsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtApellido2UsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);

            archivoRecienteActualizarBinding.txtCorreoUsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.txtDepartamentoUsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);

            archivoRecienteActualizarBinding.btnSeleccionarUsuarioDestinatarioActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.btnSeleccionarArchivoActualizarArchivoReciente.setVisibility(GONE);
            archivoRecienteActualizarBinding.btnActualizarArchivoReciente.setVisibility(GONE);

            archivoRecienteActualizarBinding.imgFotoActualizarArchivoReciente.setVisibility(VISIBLE);
            archivoRecienteActualizarBinding.txtMensajeActualizarArchivoReciente.setVisibility(VISIBLE);

            archivoRecienteActualizarBinding.imgFotoActualizarArchivoReciente.setImageResource(R.drawable.icono_contenido_no_disponible);
            archivoRecienteActualizarBinding.txtMensajeActualizarArchivoReciente.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteActualizarActivity.this);
            construirAlerta.setIcon(R.drawable.icono_advertencia);
            construirAlerta.setMessage("Pero no es posible actualizar el registro del archivo debido a que existe un error al cargar el archivo que fue seleccionado o porque sobrepaso el tamaño máximo. Por favor, intentelo de nuevo.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }


    /* Metodo que sirve para llevar el usuario(a) de regreso al fragmento de archivo reciente -
     * respectivamente. */
    private void VistaRegreso() {
        Intent intentArchivoReciente = new Intent(ArchivoRecienteActualizarActivity.this, AdministracionArchivosActivity.class);

        startActivity(intentArchivoReciente);

        finish();
    }
}
