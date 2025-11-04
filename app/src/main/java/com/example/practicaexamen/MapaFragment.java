package com.example.practicaexamen;

import android.content.Context;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

public class MapaFragment extends Fragment {

    private MapView mapView;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        // Cargar configuración de osmdroid (necesario antes de inflar MapView)
        Context appContext = context.getApplicationContext();
        Configuration.getInstance().load(appContext, PreferenceManager.getDefaultSharedPreferences(appContext));
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_mapa, container, false);
        mapView = root.findViewById(R.id.map);

        // Configuración del MapView
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(6.0); // zoom inicial
        mapView.getController().setCenter(new GeoPoint(-16.5, -68.15)); // ejemplo: Bolivia en el centro

        return root;
    }

    // Método público que llaman MainActivity/FormularioFragment para agregar un marker
    public void addMarkerAndMove(double lat, double lon, String title) {
        if (mapView == null) return;

        GeoPoint gp = new GeoPoint(lat, lon);
        // Limpiar overlays previos si quieres mantener solo uno
        mapView.getOverlays().clear();

        Marker marker = new Marker(mapView);
        marker.setPosition(gp);
        marker.setTitle(title != null ? title : "Ubicación");
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        mapView.getOverlays().add(marker);

        // Mover y hacer zoom
        mapView.getController().setZoom(15.0);
        mapView.getController().setCenter(gp);

        // Refrescar
        mapView.invalidate();
    }


//
//    public void addMarkerifAccelerometerMove(double lat, double lon, String title) {
//        if (mapView == null) return;
//
//        GeoPoint gp = new GeoPoint(lat, lon);
//        // Limpiar overlays previos si quieres mantener solo uno
//
//        Marker marker = new Marker(mapView);
//        marker.setPosition(gp);
//        marker.setTitle(title != null ? title : "Ubicación");
//        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
//        mapView.getOverlays().add(marker);
//
//        // Mover y hacer zoom
//        mapView.getController().setZoom(15.0);
//        mapView.getController().setCenter(gp);
//
//        // Refrescar
//        mapView.invalidate();
//    }


    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume(); // importante para osmdroid
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mapView != null) {
            mapView.onDetach();
        }
    }
}
