package com.example.volumemodes;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

public class AutoModeService extends Service {

    private static final String CHANNEL_ID = "auto_mode_channel";
    private static final int NOTIF_ID = 999;
    private static final String TAG = "AutoMode";

    Handler handler = new Handler();
    String lastBSSID = "";
    String currentMode = "";

    @Override
    public void onCreate() {
        super.onCreate();
        createChannel();
        startForeground(NOTIF_ID, buildNotification("Monitoring WiFi…"));

        poll();
    }

    private void poll() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                checkWifi();
                handler.postDelayed(this, 2000);
            }
        }, 2000);
    }

    private void checkWifi() {
        String bssid = null;

        try {
            WifiManager wm = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
            WifiInfo info = wm.getConnectionInfo();
            if (info != null) bssid = info.getBSSID();
        } catch (Exception e) {
            Log.e(TAG, "BSSID read error", e);
        }

        if (bssid == null || bssid.equals("02:00:00:00:00:00"))
            bssid = null;

        if ((bssid == null && lastBSSID == null) ||
                (bssid != null && bssid.equals(lastBSSID)))
            return;

        lastBSSID = bssid;
        Log.d(TAG, "BSSID changed → " + bssid);

        if (bssid == null) apply("OUTDOOR");
        else if (bssid.equals(MainActivity.HOME_BSSID)) apply("HOME");
        else if (bssid.equals(MainActivity.COLLEGE_BSSID)) apply("COLLEGE");
        else apply("OUTDOOR");
    }

    private void apply(String mode) {
        if (mode.equals(currentMode)) return;

        currentMode = mode;

        switch (mode) {
            case "HOME": ModeHelper.setHomeMode(this); break;
            case "COLLEGE": ModeHelper.setCollegeMode(this); break;
            default: ModeHelper.setOutdoorMode(this);
        }

        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.notify(NOTIF_ID, buildNotification("Mode: " + mode));

        if (MainActivity.instance != null)
            MainActivity.instance.updateModeText(mode + " (auto)");
    }

    private Notification buildNotification(String text) {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Auto Mode Active")
                .setContentText(text)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setOngoing(true)
                .build();
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel c = new NotificationChannel(
                    CHANNEL_ID,
                    "Auto Mode Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            getSystemService(NotificationManager.class).createNotificationChannel(c);
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) { return null; }
}
