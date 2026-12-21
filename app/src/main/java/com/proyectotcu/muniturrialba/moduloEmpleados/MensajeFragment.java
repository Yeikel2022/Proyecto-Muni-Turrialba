package com.proyectotcu.muniturrialba.moduloEmpleados;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.proyectotcu.muniturrialba.R;


public class MensajeFragment extends Fragment {

    //Variables globales para esta clase.
    TextView txtMensaje;
    ImageView logitoEmpleados;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_mensaje, container, false);
        logitoEmpleados = view.findViewById(R.id.img_fotoMensajeError);
        txtMensaje = view.findViewById(R.id.txt_MensajeError);

        logitoEmpleados.setImageResource(R.drawable.icono_contenido_no_disponible);


        /* Aqui lo que se esta validando es si en los argumentos (que seria algo similar -
         * a los getExtra de los intents) es distinto de nulo, y si lo es entonces muestre -
         * el mensaje de error. Pero si resulta lo contrario entonces quiere decir que es -
         * un mensaje para cuando el usuario(a) no esta autorizado(a) respectivamente. */
        if(getArguments() != null) {
            String tipoMensaje = getArguments().getString("Tipo_Mensaje");

            if("Error".equals(tipoMensaje)) {
                txtMensaje.setText(getString(R.string.ErrorFragment));
            }

        } else {
            txtMensaje.setText(getString(R.string.AutorizacionDenegada));
        }

        return view;
    }
}