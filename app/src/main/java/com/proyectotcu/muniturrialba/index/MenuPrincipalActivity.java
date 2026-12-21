package com.proyectotcu.muniturrialba.index;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.proyectotcu.muniturrialba.R;
import com.proyectotcu.muniturrialba.databinding.ActivityMenuPrincipalBinding;


public class MenuPrincipalActivity extends AppCompatActivity {

    //Variable para usar el ViewBinding de esta clase.
    private ActivityMenuPrincipalBinding activityMenuPrincipalBinding;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        activityMenuPrincipalBinding = ActivityMenuPrincipalBinding.inflate(getLayoutInflater());
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(activityMenuPrincipalBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_MenuPrincipal), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Sirve para que la aplicación siempre este en vertical:
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        /* Sirve para llamar el fragmento de perfil y ayuda, siempre y cuando el usuario(a) -
         * presione el botón respectivo. Además de que se coloca antes el fragmento del menú de -
         * forma predeterminada, de ahi el porque se puso el comando: "Fragmentos(new MenuFragment())" -
         * respectivamente. */
        Intent seccionRecorrida = getIntent();
        String seccionMostrar = seccionRecorrida.getStringExtra("Seccion_A_Mostrar");

        if ("Ayuda".equals(seccionMostrar)) {
            Fragmentos(new AyudaFragment());
            activityMenuPrincipalBinding.btnVBarraNavegacion.setSelectedItemId(R.id.itm_Ayuda);

        } else if (savedInstanceState != null) {
            activityMenuPrincipalBinding.btnVBarraNavegacion.post(new Runnable() {
                @Override
                public void run() {
                    activityMenuPrincipalBinding.btnVBarraNavegacion.setSelectedItemId(R.id.itm_Perfil);
                }
            });

        } else {
            Fragmentos(new MenuFragment());
        }

        activityMenuPrincipalBinding.btnVBarraNavegacion.setOnItemSelectedListener(menuItem -> {
            int idItem = menuItem.getItemId();

            if (idItem == R.id.itm_Menu) {
                Fragmentos(new MenuFragment());

            } else if (idItem == R.id.itm_Perfil) {
                Fragmentos(new PerfilFragment());

            } else if (idItem == R.id.itm_CarnetVirtual) {
                Fragmentos(new CarnetVirtualFragment());

            } else if (idItem == R.id.itm_Ayuda) {
                Fragmentos(new AyudaFragment());
            }

            return true;
        });
    }


    /* Este metodo sirve para poder enviar el usuario(a) hacia a las -
     * diferentes opciones de la barra de navegación de la aplicación -
     * móvil. Básicamente es lo equivalente a usar los intents en una -
     * actividad, solo que aqui son fragmentos. */
    private void Fragmentos(Fragment fragmentoSeleccionado) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.framL_PlantillaMenu, fragmentoSeleccionado).commit();
    }
}