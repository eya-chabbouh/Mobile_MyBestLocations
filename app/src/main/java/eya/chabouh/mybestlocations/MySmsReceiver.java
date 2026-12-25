package eya.chabouh.mybestlocations;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.telephony.SmsMessage;
import android.widget.Toast;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;


import com.google.android.gms.location.FusedLocationProviderClient;

import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;


//permet  BroadcastReceiverde recevoir et de traiter un événement diffusé par le système.
public class MySmsReceiver extends BroadcastReceiver {

    @SuppressLint("MissingPermission")
    @Override
    public void onReceive(Context context, Intent intent) {
        // TODO: This method is called when the BroadcastReceiver is receiving
        // an Intent broadcast.
        String messageBody,phoneNumber;
        if(intent.getAction().equals("android.provider.Telephony.SMS_RECEIVED"))
        {
            Bundle bundle =intent.getExtras();
            if (bundle != null) {
                Object[] pdus = (Object[]) bundle.get("pdus");
                final SmsMessage[] messages = new SmsMessage[pdus.length];
                for (int i = 0; i < pdus.length; i++) {
                    messages[i] = SmsMessage.createFromPdu((byte[]) pdus[i]);
                }
                if (messages.length > -1) {
                    messageBody = messages[0].getMessageBody();
                    phoneNumber = messages[0].getDisplayOriginatingAddress();

                    /*Toast.makeText(context,
                                    "Message : "+messageBody+"Reçu de la part de;"+ phoneNumber,
                                    Toast.LENGTH_LONG )
                            .show();*/

                    if(messageBody.contains(Utilities.Request_SMS)){

                        //localisation
                        FusedLocationProviderClient mClient= LocationServices.getFusedLocationProviderClient(context);
                        mClient.getLastLocation().addOnCompleteListener(new OnCompleteListener<Location>() {
                            @Override
                            public void onComplete(@NonNull Task<Location> task) {
                                if (task.isSuccessful()){
                                    Location location = task.getResult();
                                    double longitude=location.getLongitude();
                                    double latitude = location.getLatitude();
                                    SmsManager manager = SmsManager.getDefault();
                                    String mapsLink = "https://www.google.com/maps?q=" + latitude + "," + longitude;

                                    String message = Utilities.RESPONSE_SMS
                                            + "\nLatitude : " + latitude
                                            + "\nLongitude : " + longitude
                                            + "\nGoogle Maps : " + mapsLink;

                                    manager.sendTextMessage(phoneNumber, null, message, null, null);

                                    /*manager.sendTextMessage(phoneNumber,null,Utilities.RESPONSE_SMS+"#"+longitude+"#"+latitude,null,null);*/

                                }

                            }
                        });
                    }

                    if(messageBody.contains(Utilities.RESPONSE_SMS)){
                        String t[]=messageBody.trim().split("#");
                        String longitude=t[1];
                        String latitude=t[2];

                        //Notification
                        NotificationCompat.Builder  mynotif=new NotificationCompat.Builder(context,Utilities.CHANNEL_ID);
                        mynotif.setContentTitle("Position Map reçue !");
                        mynotif.setContentText("Appuyez pour voir sur Map.");
                        mynotif.setSmallIcon(android.R.drawable.ic_dialog_map);
                        mynotif.setAutoCancel(true);

                        //Action sur la notification
                        Intent i=new Intent(context,MapsActivity.class);
                        i.putExtra("longitude",longitude);
                        i.putExtra("latitude",latitude);
                        PendingIntent pi=PendingIntent.getActivity(context,1, i, PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
                        mynotif.setContentIntent(pi);


                        NotificationManagerCompat notificationManager=NotificationManagerCompat.from(context);
                        //creation du canal
                        NotificationChannel canal=new NotificationChannel(Utilities.CHANNEL_ID,
                                "canal for my best locations App",NotificationManager.IMPORTANCE_DEFAULT);
                        notificationManager.createNotificationChannel(canal);

                        notificationManager.notify(0,mynotif.build());

                    }

                }
            }
        }

    }
}