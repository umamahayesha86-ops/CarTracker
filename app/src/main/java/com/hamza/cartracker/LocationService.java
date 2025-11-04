package com.hamza.cartracker;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.location.Location;
import android.os.Build;
import android.os.IBinder;
import android.telephony.SmsManager;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LocationService extends Service {
    private static final String TAG = "LocationService";
    private FusedLocationProviderClient fused;
    private LocationCallback callback;
    private String replyTo;

    @Override
    public void onCreate() {
        super.onCreate();
        fused = LocationServices.getFusedLocationProviderClient(this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        replyTo = intent.getStringExtra("replyTo");
        startForegroundIfNeeded();

        LocationRequest req = LocationRequest.create();
        req.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        req.setInterval(2000);
        req.setFastestInterval(1000);
        req.setNumUpdates(1);

        callback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                Location loc = locationResult.getLastLocation();
                if (loc != null) {
                    sendLocationSms(loc);
                } else {
                    sendText("Unable to get location.");
                }
                stopSelf();
            }
        };

        fused.requestLocationUpdates(req, callback, getMainLooper());
        return START_NOT_STICKY;
    }

    void startForegroundIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String channelId = "loc_srv";
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (nm.getNotificationChannel(channelId) == null) {
                NotificationChannel ch = new NotificationChannel(channelId, "Car Tracker", NotificationManager.IMPORTANCE_LOW);
                nm.createNotificationChannel(ch);
            }
            Notification n = new NotificationCompat.Builder(this, channelId)
                .setContentTitle("Car Tracker running")
                .setContentText("Fetching current location...")
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .build();
            startForeground(1, n);
        }
    }

    void sendLocationSms(Location loc) {
        double lat = loc.getLatitude();
        double lon = loc.getLongitude();
        float accuracy = loc.getAccuracy();
        float speedMs = loc.getSpeed();
        double speedKmh = speedMs * 3.6;
        Date now = new Date();
        SimpleDateFormat fmt = new SimpleDateFormat("dd MMM yyyy 'at' HHmm 'hours'", Locale.ENGLISH);
        String ts = fmt.format(now);

        String maps = "https://maps.google.com/?q=" + lat + "," + lon;
        String msg = "Location:\n" +
                     "a) " + maps + "\n" +
                     String.format(Locale.ENGLISH, "b) accuracy up to %.1f meters\n", accuracy) +
                     String.format(Locale.ENGLISH, "c) speed %.1f km/h\n", speedKmh) +
                     "d) time stamp as " + ts;

        sendText(msg);
    }

    void sendText(String text) {
        try {
            if (replyTo == null) replyTo = "";
            SmsManager sm = SmsManager.getDefault();
            for (String part : sm.divideMessage(text)) {
                sm.sendTextMessage(replyTo, null, part, null, null);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to send SMS: " + e.getMessage());
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
