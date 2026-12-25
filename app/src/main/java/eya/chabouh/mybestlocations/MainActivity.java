package eya.chabouh.mybestlocations;

import android.Manifest;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.graphics.Color;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.material.navigation.NavigationBarView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import eya.chabouh.mybestlocations.databinding.ActivityMainBinding;


public class MainActivity extends AppCompatActivity {

    ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getWindow().setStatusBarColor(Color.parseColor("#0B57D0"));
        super.onCreate(savedInstanceState);
        binding=ActivityMainBinding.inflate(LayoutInflater.from(MainActivity.this));

        setContentView(binding.getRoot());

        binding.bottomNavView.setSelectedItemId(R.id.nav_home);

        binding.bottomNavView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {

                if (menuItem.getItemId()==R.id.nav_home){
                    //translation
                    getSupportFragmentManager().beginTransaction().replace(R.id.host,new Fragment_Home()).commit();
                    return true;
                }
                //permettant de récupérer l’identifiant d’un élément sélectionné dans un RecyclerView
                //  selon l’implémentation utilisée.(getitembid)
                if (menuItem.getItemId()==R.id.nav_new){
                    //translation
                    getSupportFragmentManager().beginTransaction().replace(R.id.host,new Fragment_New()).commit();
                    return true;
                }

                if (menuItem.getItemId() == R.id.nav_request) {

                    getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.host, new fragment_request())
                            .commit();

                    return true;
                }
                if (menuItem.getItemId()==R.id.nav_map){
                    //translation
                    getSupportFragmentManager().beginTransaction().replace(R.id.host,new fragment_map()).commit();
                    return true;
                }
                return false;
            }
        });
        binding.bottomNavView.setSelectedItemId(R.id.nav_home);
/*
        binding.btnFetchData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Download d=new Download();
                d.execute();
              /*  new Thread(new Runnable() {
                    @Override
                    public void run() {
                        JSONParser parser = new JSONParser();

                        JSONObject response = parser.makeHttpRequest(
                                Utilities.URL_GET_All_POSITIONS,
                                "GET",
                                null
                        );

                        android.util.Log.d("TEST_GET_ALL",
                                "Response: " + response);
                    }
                }).start();
            }
        });



        binding.BtnSendSms.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String num = binding.phone.getText().toString().trim();
                        SmsManager manager = SmsManager.getDefault();//sim par default
                        manager.sendTextMessage(num, null, Utilities.Request_SMS, null, null);

                        //permission

                    }
                });
         */


        //peremt de faire demander la permission
        ActivityCompat.requestPermissions(MainActivity.this,
                new String[]{
                        Manifest.permission.SEND_SMS,
                        Manifest.permission.READ_SMS,
                        Manifest.permission.RECEIVE_SMS,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.POST_NOTIFICATIONS,
                        },
                1);
    }
//Elle permet de vérifier si l'utilisateur a accepté ou refusé une permission.
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode==1){
            if (grantResults.length==0){
                finish();
            }
            else{
                if( grantResults[0]== PackageManager.PERMISSION_DENIED ||
                grantResults[3]==PackageManager.PERMISSION_DENIED ||
                grantResults[5]==PackageManager.PERMISSION_DENIED){
                    finish();
                }

            }
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

   /* class Download extends AsyncTask {
        AlertDialog alert;
        ArrayList<Position>data=new ArrayList<>();

        @Override
        protected void onPreExecute() {
            AlertDialog.Builder dialog = new AlertDialog.Builder(MainActivity.this);
            dialog.setTitle("Downloading.");
            dialog.setMessage("please unit...");
            alert = dialog.create();
            alert.show();
        }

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

        @Override
        protected void onPostExecute(Object o) {
            //afficher le resultat
            alert.dismiss();
            binding.lvPosition.setAdapter(new ArrayAdapter(MainActivity.this, android.R.layout.simple_list_item_1,data));
        }

    }*/
}