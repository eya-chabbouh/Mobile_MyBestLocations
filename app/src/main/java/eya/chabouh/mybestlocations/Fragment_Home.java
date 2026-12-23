package eya.chabouh.mybestlocations;

import android.app.AlertDialog;
import android.os.AsyncTask;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import eya.chabouh.mybestlocations.databinding.FragmentHomeBinding;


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

        binding.BtnSendSms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String num = binding.phone.getText().toString().trim();
                SmsManager manager = SmsManager.getDefault();//sim par default
                manager.sendTextMessage(num, null, Utilities.Request_SMS, null, null);
            }
        });
        return binding.getRoot();
    }
    //Elle permet d'exécuter une opération en arrière-plan sans bloquer l'interface.
    class Download extends AsyncTask {
        AlertDialog alert;
        ArrayList<Position>data=new ArrayList<>();
//Elle permet de préparer l'opération avant son exécution.
        @Override
        protected void onPreExecute() {
            AlertDialog.Builder dialog = new AlertDialog.Builder(requireContext());
            dialog.setTitle("Downloading.");
            dialog.setMessage("please unit...");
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
                int success=result.getInt("success");
                if(success==0){
                    String msg=result.getString("message");
                }
                else{
                    JSONArray tableau=result.getJSONArray("positions");
                    for (int i = 0; i < tableau.length(); i++) {
                        JSONObject ligne=tableau.getJSONObject(i);
                        int idposition= ligne.getInt("idposition");
                        String numero=ligne.getString("numero");
                        String pseudo=ligne.getString("pseudo");
                        String longitude=ligne.getString("longitude");
                        String latitude=ligne.getString("latitude");

                        Position position=new Position(idposition,numero,pseudo,longitude,latitude);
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
            return  null;
        }
//Elle permet d'afficher les résultats après le téléchargement.
        @Override
        protected void onPostExecute(Object o) {
            //afficher le resultat
            alert.dismiss();
            binding.lvPosition.setAdapter(new ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1,data));
        }

    }
}

