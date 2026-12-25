
package eya.chabouh.mybestlocations;

import android.os.AsyncTask;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.HashMap;

import eya.chabouh.mybestlocations.databinding.FragmentNewBinding;

public class Fragment_New extends Fragment {

    FragmentNewBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentNewBinding.inflate(inflater, container, false);

        // 1. Recevoir les coordonnees depuis Maps
        getParentFragmentManager().setFragmentResultListener(
                "position_result",
                getViewLifecycleOwner(),
                (requestKey, result) -> {

                    String longitude = result.getString("longitude");
                    String latitude = result.getString("latitude");

                    binding.edLongitude.setText(longitude);
                    binding.edLatitude.setText(latitude);
                }
        );

        // 2. Desactiver la saisie manuelle des coordonnees
        binding.edLongitude.setEnabled(false);
        binding.edLatitude.setEnabled(false);

        // 3. Bouton Ajouter
        binding.btnsave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String numero = binding.edNumero.getText().toString().trim();
                String pseudo = binding.edPesudo.getText().toString().trim();
                String longitude = binding.edLongitude.getText().toString().trim();
                String latitude = binding.edLatitude.getText().toString().trim();

                if (numero.isEmpty() || pseudo.isEmpty()
                        || longitude.isEmpty() || latitude.isEmpty()) {

                    Toast.makeText(requireContext(),
                            "Veuillez remplir tous les champs",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                AddPosition position = new AddPosition(
                        numero, pseudo, longitude, latitude
                );

                position.execute();
            }
        });

        // 4. Bouton Annuler
        binding.btnannul.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.edNumero.setText("");
                binding.edPesudo.setText("");
                binding.edLongitude.setText("");
                binding.edLatitude.setText("");

                Toast.makeText(requireContext(),
                        "Champs annulés",
                        Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnmaps.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                fragment_map map = new fragment_map();

                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.host, map)
                        .addToBackStack(null)
                        .commit();
            }
        });

        return binding.getRoot();
    }

    // Classe pour ajouter une position avec PHP
    class AddPosition extends AsyncTask<Void, Void, JSONObject> {

        String numero;
        String pseudo;
        String longitude;
        String latitude;

        AddPosition(String numero, String pseudo,
                    String longitude, String latitude) {

            this.numero = numero;
            this.pseudo = pseudo;
            this.longitude = longitude;
            this.latitude = latitude;
        }

        @Override
        protected void onPreExecute() {

            Toast.makeText(requireContext(),
                    "Enregistrement en cours...",
                    Toast.LENGTH_SHORT).show();
        }

        @Override
        protected JSONObject doInBackground(Void... voids) {

            JSONParser parser = new JSONParser();

            HashMap<String, String> params = new HashMap<>();

            params.put("numero", numero);
            params.put("pseudo", pseudo);
            params.put("longitude", longitude);
            params.put("latitude", latitude);

            JSONObject result = parser.makeHttpRequest(
                    Utilities.URL_Add_POSITIONS,
                    "GET",
                    params
            );

            return result;
        }

        @Override
        protected void onPostExecute(JSONObject result) {

            super.onPostExecute(result);

            if (!isAdded()) {
                return;
            }

            if (result != null) {
                try {

                    int success = result.getInt("success");

                    if (success == 1) {

                        Toast.makeText(requireContext(),
                                "Position ajoutée avec succès !",
                                Toast.LENGTH_LONG).show();

                        binding.edNumero.setText("");
                        binding.edPesudo.setText("");
                        binding.edLongitude.setText("");
                        binding.edLatitude.setText("");

                    } else {

                        Toast.makeText(requireContext(),
                                "Erreur lors de l'ajout",
                                Toast.LENGTH_LONG).show();
                    }

                } catch (Exception e) {

                    Toast.makeText(requireContext(),
                            "Erreur de lecture JSON",
                            Toast.LENGTH_LONG).show();
                }

            } else {

                Toast.makeText(requireContext(),
                        "Erreur de connexion au serveur",
                        Toast.LENGTH_LONG).show();
            }
        }
    }
}
