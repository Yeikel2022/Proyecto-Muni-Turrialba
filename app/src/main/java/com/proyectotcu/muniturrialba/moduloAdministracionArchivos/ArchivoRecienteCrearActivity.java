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
import com.proyectotcu.muniturrialba.databinding.ActivityArchivoRecienteCrearBinding;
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


public class ArchivoRecienteCrearActivity extends AppCompatActivity {

    //Variable para usar el ViewBinding de esta clase.
    private ActivityArchivoRecienteCrearBinding archivoRecienteCrearBinding;

    //Variables globales:
    String archivoIngresado, nombreArchivoIngresado, formatoArchivoIngresado, nombreOriginarioIngresado, primerApellidoOriginarioIngresado, segundoApellidoOriginarioIngresado,
            correoOriginarioIngresado, departamentoOriginarioIngresado, nombreDestinatarioIngresado, primerApellidoDestinatarioIngresado, segundoApellidoDestinatarioIngresado,
            correoDestinatarioIngresado, departamentoDestinatarioIngresado, nombreDestinatarioRecorrido, primerApellidoDestinatarioRecorrido, segundoApellidoDestinatarioRecorrido,
            correoDestinatarioRecorrido, departamentoDestinatarioRecorrido;

    ActivityResultLauncher<Intent> launcher;
    Gson gson = new Gson();
    Type datosParseado = new TypeToken<String>(){}.getType();

    static String nombreUsuarioTemporal, primerApellidoTemporal, segundoApellidoTemporal, correoTemporal, departamentoTemporal;
    static String archivo, nombreArchivo, formatoArchivo;
    static int puntoTipoArchivo;
    public static Boolean autorizacionArchivoCrear = false;


    //Interfaz que contiene los métodos de la entidad archivo.
    RegistroArchivoInterface registroArchivoInterface;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        archivoRecienteCrearBinding = ActivityArchivoRecienteCrearBinding.inflate(getLayoutInflater());
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(archivoRecienteCrearBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_ArchivoReciente_Crear), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        archivoRecienteCrearBinding.imgFotoCrearArchivoReciente.setVisibility(GONE);
        archivoRecienteCrearBinding.txtMensajeCrearArchivoReciente.setVisibility(GONE);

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


            /* Aqui lo que se hace es mostrar los datos que tiene el usuario originario(a) que se selecciono -
             * anteriormente. */
            Intent recuperarUsuarioDestinatario = getIntent();
            nombreDestinatarioRecorrido = recuperarUsuarioDestinatario.getStringExtra("nombre_UsuarioRecorrido");
            primerApellidoDestinatarioRecorrido = recuperarUsuarioDestinatario.getStringExtra("primerApellido_UsuarioRecorrido");
            segundoApellidoDestinatarioRecorrido = recuperarUsuarioDestinatario.getStringExtra("segundoApellido_UsuarioRecorrido");
            correoDestinatarioRecorrido = recuperarUsuarioDestinatario.getStringExtra("correoElectronico_UsuarioRecorrido");
            departamentoDestinatarioRecorrido = recuperarUsuarioDestinatario.getStringExtra("departamento_UsuarioRecorrido");


            /* Aqui lo que hace es obtener los datos originales que están relacionados al usuario destinatario(a), -
             * lo cual, indicaria que el usuario originario no selecciono un nuevo destinatario(a) respectivamente. */
            if(autorizacionArchivoCrear == true) {
                nombreDestinatarioRecorrido = gson.fromJson(nombreUsuarioTemporal, datosParseado);
                primerApellidoDestinatarioRecorrido = gson.fromJson(primerApellidoTemporal, datosParseado);
                segundoApellidoDestinatarioRecorrido = gson.fromJson(segundoApellidoTemporal, datosParseado);

                correoDestinatarioRecorrido = gson.fromJson(correoTemporal, datosParseado);
                departamentoDestinatarioRecorrido = gson.fromJson(departamentoTemporal, datosParseado);
            }

            /* Aqui lo que se hace es obtener el archivo que selecciono el usuario originario(a), esto para poder -
             * compartirlo al usuario destinario(a) respectivamente. */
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
                        Cursor cursor = getContentResolver().query(uriArchivoSeleccionado,null, null, null, null);

                        if (cursor != null && cursor.moveToFirst()) {
                            int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                            nombreArchivo = cursor.getString(index);
                            cursor.close();

                            puntoTipoArchivo = nombreArchivo.lastIndexOf(".");
                            if (puntoTipoArchivo != -1) {
                                formatoArchivo = nombreArchivo.substring(puntoTipoArchivo + 1).toUpperCase();
                            }

                            /* Aqui lo que se hace es darles el permiso de lectura de forma manual, ya que esto evita un error -
                             * cuando se ejecuta la creación del archivo. Además de guardar ese mismo archivo seleccionado por -
                             * si el usuario(a) desea agregar un nuevo destinatario(a) y así evitar que se pierda dicho archivo -
                             * seleccionado. */
                            getContentResolver().takePersistableUriPermission(uriArchivoSeleccionado, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            archivo = gson.toJson(uriArchivoSeleccionado.toString());

                            //Aqui lo que se hace es mostrar los datos del archivo seleccionado respectivamente.
                            archivoRecienteCrearBinding.txtArchivoCrearArchivoReciente.setText(uriArchivoSeleccionado.toString());
                            archivoRecienteCrearBinding.txtNombreArchivoCrearArchivoReciente.setText(nombreArchivo.substring(0, puntoTipoArchivo));
                            archivoRecienteCrearBinding.txtFormatoArchivoCrearArchivoReciente.setText(formatoArchivo);
                        }
                    }
                }
            });

            /* Aqui lo que se hace es obtener el archivo original que el usuario(a) habia seleccionado previamente. Esto se debe a que cuando el -
             * usuario(a), indepedientemente seleccionaba o no un usuario destinatario(a), la información de ese archivo desaparecia. Por lo que -
             * se coloco esta validación para recuperar dicha información respectivamente. */
            if (archivo != null) {
                Uri uriArchivoSeleccionado = Uri.parse(gson.fromJson(archivo, datosParseado));

                archivoRecienteCrearBinding.txtArchivoCrearArchivoReciente.setText(uriArchivoSeleccionado.toString());
                archivoRecienteCrearBinding.txtNombreArchivoCrearArchivoReciente.setText(nombreArchivo.substring(0, puntoTipoArchivo));
                archivoRecienteCrearBinding.txtFormatoArchivoCrearArchivoReciente.setText(formatoArchivo);
            }


            /* Aqui lo que se hace es colocar la información del usuario originario y destinatario(a) en sus respectivos -
             * campos. */
            archivoRecienteCrearBinding.txtArchivoCrearArchivoReciente.setMovementMethod(new ScrollingMovementMethod());
            archivoRecienteCrearBinding.txtNombreArchivoCrearArchivoReciente.setMovementMethod(new ScrollingMovementMethod());
            archivoRecienteCrearBinding.txtArchivoCrearArchivoReciente.setLongClickable(false);
            archivoRecienteCrearBinding.txtNombreArchivoCrearArchivoReciente.setLongClickable(false);

            archivoRecienteCrearBinding.txtNombreUsuarioOriginarioCrearArchivoReciente.setText(campoNombreOriginario);
            archivoRecienteCrearBinding.txtApellido1UsuarioOriginarioCrearArchivoReciente.setText(campoPrimerApellidoOriginario);
            archivoRecienteCrearBinding.txtApellido2UsuarioOriginarioCrearArchivoReciente.setText(campoSegundoApellidoOriginario);
            archivoRecienteCrearBinding.txtCorreoUsuarioOriginarioCrearArchivoReciente.setText(campoCorreoOriginario);
            archivoRecienteCrearBinding.txtDepartamentoUsuarioOriginarioCrearArchivoReciente.setText(campoDepartamentoOriginario);

            archivoRecienteCrearBinding.txtNombreUsuarioDestinatarioCrearArchivoReciente.setText(nombreDestinatarioRecorrido);
            archivoRecienteCrearBinding.txtApellido1UsuarioDestinatarioCrearArchivoReciente.setText(primerApellidoDestinatarioRecorrido);
            archivoRecienteCrearBinding.txtApellido2UsuarioDestinatarioCrearArchivoReciente.setText(segundoApellidoDestinatarioRecorrido);
            archivoRecienteCrearBinding.txtCorreoUsuarioDestinatarioCrearArchivoReciente.setText(correoDestinatarioRecorrido);
            archivoRecienteCrearBinding.txtDepartamentoUsuarioDestinatarioCrearArchivoReciente.setText(departamentoDestinatarioRecorrido);


            //Aqui se definen los botones de seleccionar un destinatario(a), un archivo y crear respectivamente:
            archivoRecienteCrearBinding.btnSeleccionarUsuarioDestinatarioArchivoReciente.setOnClickListener(v -> VistaAñadirDestinario(nombreDestinatarioRecorrido,
                    primerApellidoDestinatarioRecorrido, segundoApellidoDestinatarioRecorrido, correoDestinatarioRecorrido, departamentoDestinatarioRecorrido));

            archivoRecienteCrearBinding.btnSeleccionarArchivoArchivoReciente.setOnClickListener(v -> VistaAñadirArchivo());
            archivoRecienteCrearBinding.btnCrearArchivoReciente.setOnClickListener(v -> CrearNuevoRegistroArchivo(tokenAccesoGuardado, tokenRefrescadoGuardado));

        } catch (Exception error) {
            archivoRecienteCrearBinding.txtTituloCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtArchivoCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtNombreArchivoCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtFormatoArchivoCrearArchivoReciente.setVisibility(GONE);

            archivoRecienteCrearBinding.txtTituloUsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtNombreUsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtApellido1UsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtApellido2UsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtCorreoUsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtDepartamentoUsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);

            archivoRecienteCrearBinding.txtTituloUsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtNombreUsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtApellido1UsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtApellido2UsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtCorreoUsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtDepartamentoUsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);

            archivoRecienteCrearBinding.btnSeleccionarUsuarioDestinatarioArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.btnSeleccionarArchivoArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.btnCrearArchivoReciente.setVisibility(GONE);

            archivoRecienteCrearBinding.imgFotoCrearArchivoReciente.setVisibility(VISIBLE);
            archivoRecienteCrearBinding.txtMensajeCrearArchivoReciente.setVisibility(VISIBLE);

            archivoRecienteCrearBinding.imgFotoCrearArchivoReciente.setImageResource(R.drawable.icono_contenido_no_disponible);
            archivoRecienteCrearBinding.txtMensajeCrearArchivoReciente.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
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
                autorizacionArchivoCrear = false;

                nombreUsuarioTemporal = null;
                primerApellidoTemporal = null;
                segundoApellidoTemporal = null;

                correoTemporal = null;
                departamentoTemporal = null;

                Intent intentRegreso = new Intent(ArchivoRecienteCrearActivity.this, AdministracionArchivosActivity.class);

                startActivity(intentRegreso);

                finish();
            }
        });
    }


    /* Metodo que sirve para crear un registro de archivo dentro de la aplicación -
     * móvil respectivamente. */
    private void CrearNuevoRegistroArchivo(String tokenAcceso, String tokenRefrescado) {
        try {
            archivoIngresado = archivoRecienteCrearBinding.txtArchivoCrearArchivoReciente.getText().toString().trim();
            nombreArchivoIngresado = archivoRecienteCrearBinding.txtNombreArchivoCrearArchivoReciente.getText().toString().trim();
            formatoArchivoIngresado = archivoRecienteCrearBinding.txtFormatoArchivoCrearArchivoReciente.getText().toString().trim();

            nombreOriginarioIngresado = archivoRecienteCrearBinding.txtNombreUsuarioOriginarioCrearArchivoReciente.getText().toString().trim();
            primerApellidoOriginarioIngresado = archivoRecienteCrearBinding.txtApellido1UsuarioOriginarioCrearArchivoReciente.getText().toString().trim();
            segundoApellidoOriginarioIngresado = archivoRecienteCrearBinding.txtApellido2UsuarioOriginarioCrearArchivoReciente.getText().toString().trim();
            correoOriginarioIngresado = archivoRecienteCrearBinding.txtCorreoUsuarioOriginarioCrearArchivoReciente.getText().toString().trim();
            departamentoOriginarioIngresado = archivoRecienteCrearBinding.txtDepartamentoUsuarioOriginarioCrearArchivoReciente.getText().toString().trim();

            nombreDestinatarioIngresado = archivoRecienteCrearBinding.txtNombreUsuarioDestinatarioCrearArchivoReciente.getText().toString().trim();
            primerApellidoDestinatarioIngresado = archivoRecienteCrearBinding.txtApellido1UsuarioDestinatarioCrearArchivoReciente.getText().toString().trim();
            segundoApellidoDestinatarioIngresado = archivoRecienteCrearBinding.txtApellido2UsuarioDestinatarioCrearArchivoReciente.getText().toString().trim();
            correoDestinatarioIngresado = archivoRecienteCrearBinding.txtCorreoUsuarioDestinatarioCrearArchivoReciente.getText().toString().trim();
            departamentoDestinatarioIngresado = archivoRecienteCrearBinding.txtDepartamentoUsuarioDestinatarioCrearArchivoReciente.getText().toString().trim();

            boolean respuestaValidacion = ValidarRegistroArchivo(archivoIngresado, nombreArchivoIngresado, formatoArchivoIngresado, nombreOriginarioIngresado, primerApellidoOriginarioIngresado,
                    segundoApellidoOriginarioIngresado, correoOriginarioIngresado, departamentoOriginarioIngresado, nombreDestinatarioIngresado, primerApellidoDestinatarioIngresado,
                    segundoApellidoDestinatarioIngresado, correoDestinatarioIngresado, departamentoDestinatarioIngresado);

            if(respuestaValidacion != false) {

                /* Aqui lo que se esta haciendo es leer el archivo que fue seleccionado, pasar los bytes de ese archivo en una -
                 * variable de tipo: "ByteArrayOutputStream" y luego guardarlos en una lista llamada: "datosArchivo", esto para -
                 * poderlo codificar en una base 64 y así evitar perder dichos bytes que pertenecen a ese archivo. */
                InputStream lectorDatos = getContentResolver().openInputStream(Uri.parse(archivoIngresado));
                ByteArrayOutputStream cajita = new ByteArrayOutputStream();

                int datosLeidos;
                byte[] memoriaTemporal = new byte[4096];
                while((datosLeidos = lectorDatos.read(memoriaTemporal, 0, memoriaTemporal.length)) != -1) {
                    cajita.write(memoriaTemporal, 0, datosLeidos);
                }

                byte[] datosArchivo = cajita.toByteArray();
                lectorDatos.close();

                String archivoBase64 = Base64.encodeToString(datosArchivo, Base64.DEFAULT);

                /* Aqui lo que se valida es si el usuario(a) puede usar o no el token refrescado, de -
                 * forma que asi se pueda tener un buen manejo en cuanto al uso de los tokens, ya que -
                 * como tal el que se debe de usar en primera instancia es el token de acceso. */
                if(ArchivoRecienteFragment.archivoPermitirTokenRefrescado == false) {
                    registroArchivoInterface = ConexionAPI.Conexion_API_Archivo(this, false);

                } else {
                    registroArchivoInterface = ConexionAPI.Conexion_API_Archivo(this, true);
                }

                /* Aqui lo que se esta haciendo es realizar la solicitud necesaria para crear el registro de archivo -
                 * desde el API. */
                RegistroArchivoEntitie registroArchivoEntitie = new RegistroArchivoEntitie(archivoBase64, nombreArchivoIngresado, formatoArchivoIngresado, null, nombreOriginarioIngresado,
                        primerApellidoOriginarioIngresado, segundoApellidoOriginarioIngresado, correoOriginarioIngresado, departamentoOriginarioIngresado, nombreDestinatarioIngresado,
                        primerApellidoDestinatarioIngresado, segundoApellidoDestinatarioIngresado, correoDestinatarioIngresado, departamentoDestinatarioIngresado, "Pendiente");

                Call<RegistroArchivoEntitie> crearNuevoRegistroArchivo = registroArchivoInterface.crearRegistroArchivos(registroArchivoEntitie, tokenAcceso, tokenRefrescado);

                crearNuevoRegistroArchivo.enqueue(new Callback<RegistroArchivoEntitie>() {
                    @Override
                    public void onResponse(Call<RegistroArchivoEntitie> call, Response<RegistroArchivoEntitie> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(ArchivoRecienteCrearActivity.this,
                                    "¡El nuevo registro de archivo se creo exitosamente!", Toast.LENGTH_LONG).show();

                            /* Se resetean las variables globales. Esto por temas de -
                             * buenas prácticas. */
                            nombreDestinatarioRecorrido = null;
                            primerApellidoDestinatarioRecorrido = null;
                            segundoApellidoDestinatarioRecorrido = null;
                            correoDestinatarioRecorrido = null;
                            departamentoDestinatarioRecorrido = null;

                            archivoIngresado = null;
                            nombreArchivoIngresado = null;
                            formatoArchivoIngresado = null;

                            nombreOriginarioIngresado = null;
                            primerApellidoOriginarioIngresado = null;
                            segundoApellidoOriginarioIngresado = null;
                            correoOriginarioIngresado = null;
                            departamentoOriginarioIngresado = null;

                            nombreDestinatarioIngresado = null;
                            primerApellidoDestinatarioIngresado = null;
                            segundoApellidoDestinatarioIngresado = null;
                            correoDestinatarioIngresado = null;
                            departamentoDestinatarioIngresado = null;

                            archivo = null;
                            nombreArchivo = null;
                            formatoArchivo = null;

                            puntoTipoArchivo = 0;
                            autorizacionArchivoCrear = false;

                            nombreUsuarioTemporal = null;
                            primerApellidoTemporal = null;
                            segundoApellidoTemporal = null;
                            correoTemporal = null;
                            departamentoTemporal = null;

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

                                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                                construirAlerta.setIcon(R.drawable.icono_error);
                                construirAlerta.setMessage("Pero en este momento no es posible crear el registro del archivo debido a que:" + error.replace('"', ' ') + "\n\nPor favor, intentelo de nuevo.")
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
                                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                                construirAlerta.setIcon(R.drawable.icono_error);
                                construirAlerta.setMessage("Pero no es posible crear el registro del archivo en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
                    public void onFailure(Call<RegistroArchivoEntitie> call, Throwable t) {
                        /* Sirve para ver en que fallo, el usuario(a) no lo debe ver:
                         * Toast.makeText(ArchivoRecienteCrearActivity.this, t.getLocalizedMessage(), Toast.LENGTH_SHORT).show(); */
                        AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                        construirAlerta.setIcon(R.drawable.icono_error);
                        construirAlerta.setMessage("Pero no es posible crear el registro del archivo en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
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
            archivoRecienteCrearBinding.txtTituloCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtArchivoCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtNombreArchivoCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtFormatoArchivoCrearArchivoReciente.setVisibility(GONE);

            archivoRecienteCrearBinding.txtTituloUsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtNombreUsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtApellido1UsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtApellido2UsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtCorreoUsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtDepartamentoUsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);

            archivoRecienteCrearBinding.txtTituloUsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtNombreUsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtApellido1UsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtApellido2UsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtCorreoUsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtDepartamentoUsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);

            archivoRecienteCrearBinding.btnSeleccionarUsuarioDestinatarioArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.btnSeleccionarArchivoArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.btnCrearArchivoReciente.setVisibility(GONE);

            archivoRecienteCrearBinding.imgFotoCrearArchivoReciente.setVisibility(VISIBLE);
            archivoRecienteCrearBinding.txtMensajeCrearArchivoReciente.setVisibility(VISIBLE);

            archivoRecienteCrearBinding.imgFotoCrearArchivoReciente.setImageResource(R.drawable.icono_contenido_no_disponible);
            archivoRecienteCrearBinding.txtMensajeCrearArchivoReciente.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible crear el registro del archivo en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});

            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
        }
    }


    //Metodo que sirve para validar los datos del registro de archivo respectivamente.
    private boolean ValidarRegistroArchivo(String archivo, String nombreArchivo, String formatoArchivo, String nombreOriginario, String primerApellidoOriginario, String segundoApellidoOriginario,
                                           String correoOriginario, String departamentoOriginario, String nombreDestinatario, String primerApellidoDestinatario,
                                           String segundoApellidoDestinatario, String correoDestinatario, String departamentoDestinatario) {
        try {
            if (archivo.isEmpty() && nombreArchivo.isEmpty() && formatoArchivo.isEmpty() && nombreOriginario.isEmpty() && primerApellidoOriginario.isEmpty() && segundoApellidoOriginario.isEmpty() && correoOriginario.isEmpty() &&
                    departamentoOriginario.isEmpty() && nombreDestinatario.isEmpty() && primerApellidoDestinatario.isEmpty() && segundoApellidoDestinatario.isEmpty() && correoDestinatario.isEmpty() &&
                    departamentoDestinatario.isEmpty()) {

                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del archivo debido a que todos los espacios están vacios." + "\n\nPor favor, ingrese todos los campos requeridos e intentelo de nuevo.")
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

                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del archivo debido a que selecciono el mismo usuario originario(a)." + "\n\nPor favor, digite otra vez otro usuario destinatario(a) e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (archivo.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del archivo debido a que el archivo se encuentra vacio." + "\n\nPor favor, digite otra vez su archivo e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (nombreArchivo.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del archivo debido a que el nombre del archivo se encuentra vacio." + "\n\nPor favor, digite otra vez el nombre del archivo e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (formatoArchivo.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del archivo debido a que el formato del archivo se encuentra vacio." + "\n\nPor favor, digite otra vez el formato del archivo e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (nombreOriginario.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del archivo debido a que el nombre del usuario originario(a) que se necesita se encuentra vacio." + "\n\nPor favor, digite otra vez el nombre del usuario originario(a) e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (primerApellidoOriginario.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del archivo debido a que el primer apellido del usuario originario(a) se encuentra vacio." + "\n\nPor favor, digite otra vez el primer apellido del usuario originario(a) e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (segundoApellidoOriginario.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del archivo debido a que el segundo apellido del usuario originario(a) se encuentra vacio." + "\n\nPor favor, digite otra vez el segundo apellido del usuario originario(a) e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (correoOriginario.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del archivo debido a que el correo electrónico del usuario originario(a) se encuentra vacio." + "\n\nPor favor, digite otra vez el correo eletrónico del usuario originario(a) e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (departamentoOriginario.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del archivo debido a que el departamento del usuario originario(a) se encuentra vacio." + "\n\nPor favor, digite otra vez el departamento del usuario originario(a) e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (nombreDestinatario.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del archivo debido a que el nombre del usuario destinatario(a) que se necesita se encuentra vacio." + "\n\nPor favor, digite otra vez el nombre del usuario destinatario(a) e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (primerApellidoDestinatario.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del archivo debido a que el primer apellido del usuario destinatario(a) se encuentra vacio." + "\n\nPor favor, digite otra vez el primer apellido del usuario destinatario(a) e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (segundoApellidoDestinatario.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del archivo debido a que el segundo apellido del usuario destinatario(a) se encuentra vacio." + "\n\nPor favor, digite otra vez el segundo apellido del usuario destinatario(a) e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (correoDestinatario.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del archivo debido a que el correo electrónico del usuario destinatario(a) se encuentra vacio." + "\n\nPor favor, digite otra vez el correo electrónico del usuario destinatario(a) e intentelo de nuevo.")
                        .setTitle("¡Lo sentimos!");

                construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {}});


                AlertDialog ejecutarMensaje = construirAlerta.create();
                ejecutarMensaje.show();
                return false;
            }


            if (departamentoDestinatario.isEmpty()) {
                AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
                construirAlerta.setIcon(R.drawable.icono_advertencia);
                construirAlerta.setMessage("Pero no se pudo crear el registro del archivo debido a que el departamento del usuario destinatario(a) se encuentra vacio." + "\n\nPor favor, digite otra vez el departamento del usuario destinatario(a) e intentelo de nuevo.")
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
            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
            construirAlerta.setIcon(R.drawable.icono_error);
            construirAlerta.setMessage("Pero no es posible crear el registro del archivo en estos momentos debido a un problema técnico. Por favor, intentelo más tarde." + "\n\nSi el problema persiste, entonces contactese con el personal técnico.")
                    .setTitle("¡Lo sentimos!");

            construirAlerta.setNeutralButton("Ok.", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {}});


            AlertDialog ejecutarMensaje = construirAlerta.create();
            ejecutarMensaje.show();
            return false;
        }
    }


    //Metodo que sirve para añadir un nuevo usuario destinatario(a) respectivamente.
    private void VistaAñadirDestinario(String nombreDestinarioActual, String primerApellidoDestinarioActual,
                                       String segundoApellidoDestinarioActual, String correoDestinarioActual,
                                       String departamentoDestinarioActual) {

        /* Se resetean estas variables para evitar posibles enredos, y también porque es -
         * una buena práctica. */
        nombreUsuarioTemporal = null;
        primerApellidoTemporal = null;
        segundoApellidoTemporal = null;

        correoTemporal = null;
        departamentoTemporal = null;
        autorizacionArchivoCrear = false;

        /* Aqui lo que se hace es validar si los datos del usuario destinatario(a) son distintos a nulo, si es así, -
         * entonces se guardarian en unas variables globales para tenerlos ahi temporalmente, esto en dado caso que -
         * el usuario(a) quiera añadir un nuevo usuario destinatario(a). */
        if(nombreDestinarioActual != null && primerApellidoDestinarioActual != null && segundoApellidoDestinarioActual != null &&
                correoDestinarioActual != null && departamentoDestinarioActual != null) {

            nombreUsuarioTemporal = gson.toJson(nombreDestinarioActual);
            primerApellidoTemporal = gson.toJson(primerApellidoDestinarioActual);
            segundoApellidoTemporal = gson.toJson(segundoApellidoDestinarioActual);

            correoTemporal = gson.toJson(correoDestinarioActual);
            departamentoTemporal = gson.toJson(departamentoDestinarioActual);
        }

        Intent intentUsuarioEmpleado = new Intent(ArchivoRecienteCrearActivity.this, UsuarioEmpleadoActivity.class);
        intentUsuarioEmpleado.putExtra("Tipo_De_Accion", "Crear_ArchivoReciente");
        intentUsuarioEmpleado.putExtra("Regresar", "ArchivoRecienteCrear");

        startActivity(intentUsuarioEmpleado);

        finish();
    }


    //Metodo que sirve para añadir un nuevo archivo respectivamente.
    private void VistaAñadirArchivo() {
        try {
            Intent intentSeleccionarArchivo = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intentSeleccionarArchivo.setType("application/pdf");
            intentSeleccionarArchivo.addCategory(Intent.CATEGORY_OPENABLE);

            launcher.launch(intentSeleccionarArchivo);

        } catch (Exception error) {
            archivoRecienteCrearBinding.txtTituloCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtArchivoCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtNombreArchivoCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtFormatoArchivoCrearArchivoReciente.setVisibility(GONE);

            archivoRecienteCrearBinding.txtTituloUsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtNombreUsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtApellido1UsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtApellido2UsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtCorreoUsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtDepartamentoUsuarioOriginarioCrearArchivoReciente.setVisibility(GONE);

            archivoRecienteCrearBinding.txtTituloUsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtNombreUsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtApellido1UsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtApellido2UsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtCorreoUsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.txtDepartamentoUsuarioDestinatarioCrearArchivoReciente.setVisibility(GONE);

            archivoRecienteCrearBinding.btnSeleccionarUsuarioDestinatarioArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.btnSeleccionarArchivoArchivoReciente.setVisibility(GONE);
            archivoRecienteCrearBinding.btnCrearArchivoReciente.setVisibility(GONE);

            archivoRecienteCrearBinding.imgFotoCrearArchivoReciente.setVisibility(VISIBLE);
            archivoRecienteCrearBinding.txtMensajeCrearArchivoReciente.setVisibility(VISIBLE);

            archivoRecienteCrearBinding.imgFotoCrearArchivoReciente.setImageResource(R.drawable.icono_contenido_no_disponible);
            archivoRecienteCrearBinding.txtMensajeCrearArchivoReciente.setText(getString(R.string.ErrorFragment));

            AlertDialog.Builder construirAlerta = new AlertDialog.Builder(ArchivoRecienteCrearActivity.this);
            construirAlerta.setIcon(R.drawable.icono_advertencia);
            construirAlerta.setMessage("Pero no es posible crear el registro del archivo debido a que existe un error al cargar el archivo que fue seleccionado o porque sobrepaso el tamaño máximo. Por favor, intentelo de nuevo.")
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
        Intent intentAdministracionArchivos = new Intent(ArchivoRecienteCrearActivity.this, AdministracionArchivosActivity.class);

        startActivity(intentAdministracionArchivos);

        finish();
    }
}
