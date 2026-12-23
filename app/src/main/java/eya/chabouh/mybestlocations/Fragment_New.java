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
    public View onCreateView(LayoutInflater inflater, ViewGroup container,Bundle savedInstanceState) {
    binding=FragmentNewBinding.inflate(inflater);

    binding.btnsave.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {

            // Recuperer les informations du formulaire
            String numero = binding.edNumero.getText().toString().trim();
            String pseudo = binding.edPesudo.getText().toString().trim();
            String longitude = binding.edLongitude.getText().toString().trim();
            String latitude = binding.edLatitude.getText().toString().trim();

            // Verifier les champs
            if (numero.isEmpty() || pseudo.isEmpty() || longitude.isEmpty() || latitude.isEmpty()) {
                Toast.makeText(requireContext(),
                        "Veuillez remplir tous les champs",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            //instante de thread
            AddPosition position=new AddPosition();
            position.execute();
        }
    });


        // Bouton Annuler
        binding.btnannul.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.edNumero.setText("");
                binding.edPesudo.setText("");
                binding.edLongitude.setText("");
                binding.edLatitude.setText("");

                Toast.makeText(requireContext(), "Champs annulés", Toast.LENGTH_SHORT).show();
            }
        });

    return  binding.getRoot();

    }


    class AddPosition extends AsyncTask{
        @Override
        protected void onPreExecute() {
            Toast.makeText(Fragment_New.this.getActivity(), "start....", Toast.LENGTH_SHORT).show();
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            JSONParser parser=new JSONParser();
            HashMap<String,String>params=new HashMap<>();
            params.put("numero",binding.edNumero.getText().toString());
            params.put("pseudo",binding.edPesudo.getText().toString());
            params.put("longitude",binding.edLongitude.getText().toString());
            params.put("latitude",binding.edLatitude.getText().toString());
            JSONObject result=parser.makeHttpRequest(Utilities.URL_Add_POSITIONS,"GET",params);
            return null;
        }

        @Override
        protected void onPostExecute(Object o) {
            super.onPostExecute(o);
        }
    }


}