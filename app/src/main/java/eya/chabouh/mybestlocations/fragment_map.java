
package eya.chabouh.mybestlocations;

import android.app.AlertDialog;
import android.location.Address;
import android.location.Geocoder;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.CameraUpdateFactory;

import java.util.List;
import java.util.Locale;

public class fragment_map extends Fragment implements OnMapReadyCallback {

    private GoogleMap mMap;
    private Marker marker;

    private EditText txtSearch;
    private Button btnSearch;
    private Button btnSelectPosition;

    private LatLng selectedPosition;

    public fragment_map() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        txtSearch = view.findViewById(R.id.txtSearch);
        btnSearch = view.findViewById(R.id.btnSearch);
        btnSelectPosition = view.findViewById(R.id.btnSelectPosition);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getChildFragmentManager()
                        .findFragmentById(R.id.map_container);

        if (mapFragment == null) {

            mapFragment = SupportMapFragment.newInstance();

            getChildFragmentManager()
                    .beginTransaction()
                    .replace(R.id.map_container, mapFragment)
                    .commit();
        }

        mapFragment.getMapAsync(this);


        // Rechercher un lieu
        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String lieu = txtSearch.getText().toString().trim();

                if (!lieu.isEmpty()) {

                    Recherche recherche = new Recherche();
                    recherche.execute(lieu);

                } else {

                    Toast.makeText(requireContext(),
                            "Saisir un lieu à rechercher",
                            Toast.LENGTH_SHORT).show();

                }
            }
        });


        // Confirmer la position sélectionnée
        btnSelectPosition.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (selectedPosition != null) {

                    double longitude = selectedPosition.longitude;
                    double latitude = selectedPosition.latitude;

                    // Envoyer les coordonnées vers Fragment_Home
                    Bundle result = new Bundle();

                    result.putString("longitude",
                            String.valueOf(longitude));

                    result.putString("latitude",
                            String.valueOf(latitude));

                    getParentFragmentManager().setFragmentResult(
                            "position_result",
                            result
                    );

                    // Retourner vers Fragment_Home
                    getParentFragmentManager().popBackStack();

                } else {

                    Toast.makeText(requireContext(),
                            "Sélectionner une position sur la carte",
                            Toast.LENGTH_SHORT).show();

                }

            }
        });

    }


    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {

        mMap = googleMap;

        // Activer les boutons de zoom
        mMap.getUiSettings().setZoomControlsEnabled(true);

        // Activer les gestes de déplacement et de zoom
        mMap.getUiSettings().setZoomGesturesEnabled(true);

        mMap.getUiSettings().setScrollGesturesEnabled(true);

        // Position initiale : Tunis
        LatLng tunis = new LatLng(36.8065, 10.1815);

        mMap.moveCamera(
                CameraUpdateFactory.newLatLngZoom(tunis, 12f)
        );


        // Sélectionner une position sur la carte
        mMap.setOnMapClickListener(latLng -> {

            ajouterMarqueur(latLng);

        });

    }


    // Ajouter un marqueur sur la carte
    private void ajouterMarqueur(LatLng latLng) {

        // Supprimer ancien marqueur
        if (marker != null) {

            marker.remove();

        }

        // Ajouter nouveau marqueur
        marker = mMap.addMarker(
                new MarkerOptions()
                        .position(latLng)
                        .title("Position sélectionnée")
        );

        selectedPosition = latLng;

    }


    // Classe AsyncTask pour rechercher un lieu
    class Recherche extends AsyncTask<String, Void, LatLng> {

        @Override
        protected void onPreExecute() {

            Toast.makeText(requireContext(),
                    "Recherche en cours...",
                    Toast.LENGTH_SHORT).show();

        }

        @Override
        protected LatLng doInBackground(String... params) {

            try {

                Geocoder geocoder = new Geocoder(
                        requireContext(),
                        Locale.getDefault()
                );

                List<Address> adresses =
                        geocoder.getFromLocationName(params[0], 1);

                if (adresses != null && !adresses.isEmpty()) {

                    Address adresse = adresses.get(0);

                    return new LatLng(
                            adresse.getLatitude(),
                            adresse.getLongitude()
                    );

                }

            } catch (Exception e) {

                e.printStackTrace();

            }

            return null;
        }


        @Override
        protected void onPostExecute(LatLng resultat) {

            if (resultat != null && mMap != null) {

                // Déplacer la carte vers le lieu recherché
                mMap.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(resultat, 16f)
                );

                // Ajouter un marqueur
                ajouterMarqueur(resultat);

            } else {

                Toast.makeText(requireContext(),
                        "Lieu introuvable",
                        Toast.LENGTH_SHORT).show();

            }

        }

    }

}
