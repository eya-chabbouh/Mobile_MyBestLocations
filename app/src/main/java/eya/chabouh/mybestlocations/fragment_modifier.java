
package eya.chabouh.mybestlocations;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

public class fragment_modifier extends Fragment {

    EditText edNumero, edPseudo, edLongitude, edLatitude;
    Button btnModifier, btnAnnuler;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_modifier, container, false);

        edNumero = view.findViewById(R.id.edNumero);
        edPseudo = view.findViewById(R.id.edPseudo);
        edLongitude = view.findViewById(R.id.edLongitude);
        edLatitude = view.findViewById(R.id.edLatitude);

        btnModifier = view.findViewById(R.id.btnModifier);
        btnAnnuler = view.findViewById(R.id.btnAnnuler);

        // Récupérer les anciennes informations
        Bundle args = getArguments();

        if (args != null) {
            edNumero.setText(args.getString("numero"));
            edPseudo.setText(args.getString("pseudo"));
            edLongitude.setText(args.getString("longitude"));
            edLatitude.setText(args.getString("latitude"));
        }

        // Bouton Modifier
        btnModifier.setOnClickListener(v -> {

            String numero = edNumero.getText().toString().trim();
            String pseudo = edPseudo.getText().toString().trim();
            String longitude = edLongitude.getText().toString().trim();
            String latitude = edLatitude.getText().toString().trim();

            if (numero.isEmpty() || pseudo.isEmpty()
                    || longitude.isEmpty() || latitude.isEmpty()) {

                Toast.makeText(requireContext(),
                        "Veuillez remplir tous les champs",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (args == null) {
                Toast.makeText(requireContext(),
                        "Erreur : position introuvable",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Bundle result = new Bundle();
            result.putBoolean("valider", true);
            result.putInt("idposition", args.getInt("idposition"));
            result.putString("numero", numero);
            result.putString("pseudo", pseudo);
            result.putString("longitude", longitude);
            result.putString("latitude", latitude);

            getParentFragmentManager().setFragmentResult(
                    "modifier_form_result", result);

            getParentFragmentManager().popBackStack();
        });

        // Bouton Annuler
        btnAnnuler.setOnClickListener(v -> {
            getParentFragmentManager().popBackStack();
        });

        return view;
    }
}
