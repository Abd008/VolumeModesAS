package com.example.volumemodes;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiManager;
import android.widget.Toast;

public class WifiReceiver extends BroadcastReceiver {

    private final String HOME_SSID = "\"Athri\"";
    private final String COLLEGE_SSID = "\"DRAIT Wi-Fi\"";   // <-- Added College SSID
    private final String HOME2_SSID = "\"Athri_5G\"";
    @Override
    public void onReceive(Context context, Intent intent) {

        ConnectivityManager cm = (ConnectivityManager)
                context.getSystemService(Context.CONNECTIVITY_SERVICE);

        Network net = cm.getActiveNetwork();
        if (net == null) {
            callOutdoor(context);
            return;
        }

        NetworkCapabilities caps = cm.getNetworkCapabilities(net);

        if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {

            WifiManager wifiManager = (WifiManager)
                    context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);

            String ssid = wifiManager.getConnectionInfo().getSSID();

            Toast.makeText(context, "Detected SSID: " + ssid, Toast.LENGTH_LONG).show();

            // Compare SSID
            if (ssid.equals(COLLEGE_SSID)) {
                callCollege(context);
            }
            else if (ssid.equals(HOME_SSID)) {
                callHome(context);
            }else
            if (ssid.equals(HOME2_SSID)) {
                callHome(context);
            }
            else {
                callOutdoor(context);
            }
        }
        else {
            callOutdoor(context);
        }
    }

    private void callCollege(Context ctx) {
        if (MainActivity.instance != null)
            MainActivity.instance.autoCollege();
    }

    private void callHome(Context ctx) {
        if (MainActivity.instance != null)
            MainActivity.instance.autoHome();
    }

    private void callOutdoor(Context ctx) {
        if (MainActivity.instance != null)
            MainActivity.instance.autoOutdoor();
    }
}
