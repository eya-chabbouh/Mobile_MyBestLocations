
package eya.chabouh.mybestlocations;

import android.app.AlertDialog;
import android.os.AsyncTask;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;

import eya.chabouh.mybestlocations.databinding.FragmentHomeBinding;
import android.widget.TextView;

public class Fragment_Home extends Fragment {

    /* FragmentHomeBinding binding=new FragmentHomeBinding();*/
    FragmentHomeBinding binding;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        /*  return inflater.inflate(R.layout.fragment__home, container, false);*/

        binding.btnFetchData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //thread: permet d'effecuter des taches sans bloquer l'interface de l'application
                Download d = new Download();
                d.execute();
            }
        });


        // Lorsqu'on clique sur une position, afficher Modifier ou Supprimer
        binding.lvPosition.setOnItemClickListener((parent, view, position, id) -> {

            Position p = (Position) parent.getItemAtPosition(position);

            String[] choix = {"Modifier", "Supprimer"};

            AlertDialog.Builder dialog = new AlertDialog.Builder(requireContext());

            dialog.setTitle("Gestion de position");

            dialog.setItems(choix, (dialogInterface, which) -> {

                if (which == 0) {
                    // Modifier la position
                    modifierPosition(p);
                } else {
                    // Supprimer la position
                    supprimerPosition(p);
                }

            });

            dialog.show();

        });
        // Récupérer les informations du formulaire de modification
        getParentFragmentManager().setFragmentResultListener(
                "modifier_form_result",
                getViewLifecycleOwner(),
                (requestKey, result) -> {

                    if (result.getBoolean("valider")) {

                        Update u = new Update();

                        u.execute(
                                String.valueOf(result.getInt("idposition")),
                                result.getString("numero"),
                                result.getString("pseudo"),
                                result.getString("longitude"),
                                result.getString("latitude")
                        );
                    }
                }
        );

        return binding.getRoot();
    }


    //Elle permet d'exécuter une opération en arrière-plan sans bloquer l'interface.
    class Download extends AsyncTask {

        AlertDialog alert;
        ArrayList<Position> data = new ArrayList<>();

        //Elle permet de préparer l'opération avant son exécution.
        @Override
        protected void onPreExecute() {

            AlertDialog.Builder dialog = new AlertDialog.Builder(requireContext());

            dialog.setTitle("Downloading.");
            dialog.setMessage("please wait...");

            alert = dialog.create();
            alert.show();
        }

        //Elle permet d'exécuter le téléchargement des données en arrière-plan.
        @Override
        protected Object doInBackground(Object[] objects) {

            //thread
            JSONParser parser = new JSONParser();

            JSONObject result = parser.makeRequest(Utilities.URL_GET_All_POSITIONS);

            try {

                int success = result.getInt("success");

                if (success == 0) {

                    String msg = result.getString("message");

                } else {

                    JSONArray tableau = result.getJSONArray("positions");

                    for (int i = 0; i < tableau.length(); i++) {

                        JSONObject ligne = tableau.getJSONObject(i);

                        int idposition = ligne.getInt("idposition");
                        String numero = ligne.getString("numero");
                        String pseudo = ligne.getString("pseudo");
                        String longitude = ligne.getString("longitude");
                        String latitude = ligne.getString("latitude");

                        Position position = new Position(
                                idposition, numero, pseudo, longitude, latitude
                        );

                        data.add(position);

                    }
                }

            } catch (JSONException e) {

                throw new RuntimeException(e);

            }


            try {

                Thread.sleep(1000);

            } catch (InterruptedException e) {

                throw new RuntimeException(e);

            }

            return null;
        }

        //Elle permet d'afficher les résultats après le téléchargement.
        @Override
        protected void onPostExecute(Object o) {

            //afficher le resultat
            alert.dismiss();

            binding.lvPosition.setAdapter(new ArrayAdapter<Position>(
                    requireContext(),
                    0,
                    data
            ) {
                @Override
                public View getView(int position, View convertView, ViewGroup parent) {

                    View view = LayoutInflater.from(requireContext())
                            .inflate(R.layout.item_position, parent, false);

                    Position p = getItem(position);

                    TextView pseudo = view.findViewById(R.id.tvPseudo);
                    TextView numero = view.findViewById(R.id.tvNumero);
                    TextView longitude = view.findViewById(R.id.tvLongitude);
                    TextView latitude = view.findViewById(R.id.tvLatitude);

                    pseudo.setText(p.pseudo);
                    numero.setText("Numéro : " + p.numero);
                    longitude.setText("Longitude : " + p.longitude);
                    latitude.setText("Latitude : " + p.latitude);

                    view.findViewById(R.id.btnModifier)
                            .setOnClickListener(v -> modifierPosition(p));

                    view.findViewById(R.id.btnSupprimer)
                            .setOnClickListener(v -> supprimerPosition(p));

                    return view;
                }
            });

        }

    }


    //Elle permet de modifier une position.
    //Elle affiche d'abord Google Maps pour choisir longitude et latitude.
    private void modifierPosition(Position p) {

        // Récupérer les coordonnées sélectionnées depuis Google Maps
        getParentFragmentManager().setFragmentResultListener(
                "position_result",
                this,
                (requestKey, result) -> {

                    String longitude = result.getString("longitude");
                    String latitude = result.getString("latitude");

                    // Afficher le formulaire après la sélection sur la carte
                    afficherFormulaireModification(p, longitude, latitude);

                }
        );

        // Afficher le fragment Google Maps
        getParentFragmentManager()
                .beginTransaction()
                .replace(R.id.host, new fragment_map())
                .addToBackStack(null)
                .commit();

    }


    //Elle permet d'afficher le formulaire de modification.
    // Elle permet d'ouvrir le formulaire de modification.
    private void afficherFormulaireModification(Position p,
                                                String longitude,
                                                String latitude) {

        Bundle bundle = new Bundle();

        bundle.putInt("idposition", p.idposition);
        bundle.putString("numero", p.numero);
        bundle.putString("pseudo", p.pseudo);
        bundle.putString("longitude", longitude);
        bundle.putString("latitude", latitude);

        fragment_modifier fragment = new fragment_modifier();

        fragment.setArguments(bundle);

        getParentFragmentManager()
                .beginTransaction()
                .replace(R.id.host, fragment)
                .addToBackStack(null)
                .commit();
    }


    //Elle permet d'exécuter la modification en arrière-plan.
    class Update extends AsyncTask<String, Void, JSONObject> {

        @Override
        protected JSONObject doInBackground(String... params) {

            JSONParser parser = new JSONParser();

            try {

                String url = Utilities.URL_UPDATE_POSITIONS
                        + "?idposition=" + URLEncoder.encode(params[0], "UTF-8")
                        + "&numero=" + URLEncoder.encode(params[1], "UTF-8")
                        + "&pseudo=" + URLEncoder.encode(params[2], "UTF-8")
                        + "&longitude=" + URLEncoder.encode(params[3], "UTF-8")
                        + "&latitude=" + URLEncoder.encode(params[4], "UTF-8");

                JSONObject result = parser.makeRequest(url);

                return result;

            } catch (Exception e) {

                e.printStackTrace();

            }

            return null;
        }

        //Elle permet d'afficher le résultat après la modification.
        @Override
        protected void onPostExecute(JSONObject result) {

            try {

                if (result != null && result.getInt("success") == 1) {

                    Toast.makeText(requireContext(),
                            "Modification avec succès",
                            Toast.LENGTH_SHORT).show();

                    // Actualiser la liste
                    Download d = new Download();
                    d.execute();

                } else {

                    Toast.makeText(requireContext(),
                            "Erreur de modification",
                            Toast.LENGTH_SHORT).show();

                }

            } catch (JSONException e) {

                e.printStackTrace();

            }

        }

    }


    //Elle permet de supprimer une position.
    private void supprimerPosition(Position p) {

        AlertDialog.Builder dialog = new AlertDialog.Builder(requireContext());

        dialog.setTitle("Confirmation");

        dialog.setMessage("Voulez-vous vraiment supprimer cette position ?");

        dialog.setPositiveButton("Oui", (dialogInterface, which) -> {

            // Exécuter la suppression
            Delete d = new Delete();

            d.execute(String.valueOf(p.idposition));

        });

        dialog.setNegativeButton("Non", null);

        dialog.show();

    }


    //Elle permet d'exécuter la suppression en arrière-plan.
    class Delete extends AsyncTask<String, Void, JSONObject> {

        @Override
        protected JSONObject doInBackground(String... params) {

            JSONParser parser = new JSONParser();

            try {

                String url = Utilities.URL_DELETE_POSITIONS
                        + "?idposition=" + URLEncoder.encode(params[0], "UTF-8");

                JSONObject result = parser.makeRequest(url);

                return result;

            } catch (Exception e) {

                e.printStackTrace();

            }

            return null;
        }

        //Elle permet d'afficher le résultat après la suppression.
        @Override
        protected void onPostExecute(JSONObject result) {

            try {

                if (result != null && result.getInt("success") == 1) {

                    Toast.makeText(requireContext(),
                            "Suppression avec succès",
                            Toast.LENGTH_SHORT).show();

                    // Actualiser la liste
                    Download d = new Download();
                    d.execute();

                } else {

                    Toast.makeText(requireContext(),
                            "Erreur de suppression",
                            Toast.LENGTH_SHORT).show();

                }

            } catch (JSONException e) {

                e.printStackTrace();

            }

        }

    }

}
