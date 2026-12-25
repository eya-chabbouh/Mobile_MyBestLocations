
package eya.chabouh.mybestlocations;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import eya.chabouh.mybestlocations.databinding.FragmentRequestBinding;

public class fragment_request extends Fragment {

    private FragmentRequestBinding binding;

    private static final int SMS_PERMISSION_CODE = 100;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentRequestBinding.inflate(inflater, container, false);

        binding.BtnSendSms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String num = binding.phone.getText().toString().trim();

                if (num.isEmpty()) {
                    binding.phone.setError("Saisir le numéro");
                    return;
                }

                // Vérifier la permission SMS
                if (ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.SEND_SMS
                ) != PackageManager.PERMISSION_GRANTED) {

                    requestPermissions(
                            new String[]{Manifest.permission.SEND_SMS},
                            SMS_PERMISSION_CODE
                    );

                    return;
                }

                envoyerSMS(num);
            }
        });

        return binding.getRoot();
    }

    // Logique originale d'envoi SMS
    private void envoyerSMS(String num) {

        try {

            SmsManager manager = SmsManager.getDefault();

            manager.sendTextMessage(
                    num,
                    null,
                    Utilities.Request_SMS,
                    null,
                    null
            );

            Toast.makeText(requireContext(),
                    "Demande de position envoyée",
                    Toast.LENGTH_SHORT).show();

        } catch (Exception e) {

            Toast.makeText(requireContext(),
                    "Erreur d'envoi SMS : " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    // Résultat de la permission SMS
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == SMS_PERMISSION_CODE) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                String num = binding.phone.getText().toString().trim();

                if (!num.isEmpty()) {
                    envoyerSMS(num);
                }

            } else {

                Toast.makeText(requireContext(),
                        "Permission SMS refusée",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
