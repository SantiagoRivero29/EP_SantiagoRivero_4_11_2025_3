package com.example.practicaexamen;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class FormularioFragment extends Fragment {

    private EditText etDireccion;
    private Button btnBuscar;
    private TextView tvResultado;
    private OnAddressSearchedListener listener;

    public interface OnAddressSearchedListener {
        void onAddressSearched(double lat, double lon, String address);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        // Activity debe implementar la interfaz
        if (context instanceof OnAddressSearchedListener) {
            listener = (OnAddressSearchedListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " debe implementar OnAddressSearchedListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_formulario, container, false);
        etDireccion = root.findViewById(R.id.et_direccion);
        btnBuscar = root.findViewById(R.id.btn_buscar);
        tvResultado = root.findViewById(R.id.tv_resultado);

        btnBuscar.setOnClickListener(v -> {
            String direccion = etDireccion.getText().toString().trim();
            if (TextUtils.isEmpty(direccion)) {
                Toast.makeText(getContext(), "Escribe una dirección", Toast.LENGTH_SHORT).show();
                return;
            }
            // Realizar geocodificación en background
            new GeocodeTask().execute(direccion);
        });

        return root;
    }

    // AsyncTask simple para geocodificar (ejecutar en background)
    private class GeocodeTask extends AsyncTask<String, Void, Address> {
        private String query;

        @Override
        protected Address doInBackground(String... strings) {
            query = strings[0];
            Geocoder geocoder = new Geocoder(getContext(), Locale.getDefault());
            try {
                List<Address> addresses = geocoder.getFromLocationName(query, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    return addresses.get(0);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Address address) {
            if (address != null) {
                double lat = address.getLatitude();
                double lon = address.getLongitude();
                String display = address.getAddressLine(0) != null ? address.getAddressLine(0) : query;
                tvResultado.setText(String.format(Locale.getDefault(),
                        "Encontrado: %s\nLat: %.6f, Lon: %.6f", display, lat, lon));
                // Notificar a la actividad (y esta a MapaFragment)
                listener.onAddressSearched(lat, lon, display);
            } else {
                tvResultado.setText("No se encontró la dirección.");
                Toast.makeText(getContext(), "No se encontró la dirección", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }
}
