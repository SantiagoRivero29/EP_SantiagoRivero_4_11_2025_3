package com.example.practicaexamen;

import android.Manifest;
import android.os.Build;
import android.os.Bundle;

import com.example.practicaexamen.AccelerometerFragment;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentManager;

public class MainActivity extends AppCompatActivity implements FormularioFragment.OnAddressSearchedListener {

    private static final int REQUEST_PERMISSIONS_REQUEST_CODE = 1;
    private MapaFragment mapaFragment;
    private AccelerometerFragment accelerometerFragment;
    private GiroscopeFragment giroscopeFragment;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Agregar fragments (si no están presentes aún)
        FragmentManager fm = getSupportFragmentManager();

        if (fm.findFragmentById(R.id.fragment_form_container) == null) {
            fm.beginTransaction()
                    .replace(R.id.fragment_form_container, new FormularioFragment())
                    .commit();
        }

        if (fm.findFragmentById(R.id.fragment_acelerometro) == null) {
            accelerometerFragment = new AccelerometerFragment();
            fm.beginTransaction()
                    .replace(R.id.fragment_acelerometro, accelerometerFragment)
                    .commit();
        } else {
            accelerometerFragment = (AccelerometerFragment) fm.findFragmentById(R.id.fragment_acelerometro);
        }



        if (fm.findFragmentById(R.id.fragment_giroscopio) == null) {
            giroscopeFragment = new GiroscopeFragment();
            fm.beginTransaction()
                    .replace(R.id.fragment_giroscopio, giroscopeFragment)
                    .commit();
        } else {
            giroscopeFragment = (GiroscopeFragment) fm.findFragmentById(R.id.fragment_giroscopio);
        }



        if (fm.findFragmentById(R.id.fragment_map_container) == null) {
            mapaFragment = new MapaFragment();
            fm.beginTransaction()
                    .replace(R.id.fragment_map_container, mapaFragment)
                    .commit();
        } else {
            mapaFragment = (MapaFragment) fm.findFragmentById(R.id.fragment_map_container);
        }

        requestPermissionsIfNecessary();
    }

    // Implementación de la interfaz: recibe lat/lon desde FormularioFragment
    @Override
    public void onAddressSearched(double lat, double lon, String address) {
        // Reenvía a MapaFragment para crear marker y centrar mapa
        if (mapaFragment != null) {
            mapaFragment.addMarkerAndMove(lat, lon, address);
        }
    }

    // Pedir permisos (WRITE_EXTERNAL_STORAGE es opcional en >29)
    private void requestPermissionsIfNecessary() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            String[] permissions = new String[] {
                    Manifest.permission.INTERNET,
                    Manifest.permission.ACCESS_NETWORK_STATE,
                    Manifest.permission.ACCESS_FINE_LOCATION
            };
            ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSIONS_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        // Aquí podrías manejar permisos denegados; por simplicidad solo aceptamos
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }
}
