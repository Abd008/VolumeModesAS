package com.example.volumemodes;

import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button btnCollege, btnHome, btnOutdoor;
    TextView modeText;

    AudioManager audioManager;
    NotificationManager notificationManager;

    public static MainActivity instance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        instance = this;

        btnCollege     = findViewById(R.id.btnCollege);
        btnHome        = findViewById(R.id.btnHome);
        btnOutdoor     = findViewById(R.id.btnOutdoor);
        modeText       = findViewById(R.id.modeText);

        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        checkDndPermission();

        if (!Settings.System.canWrite(this)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        }

        // Manual buttons
        btnCollege.setOnClickListener(v -> setCollegeMode());
        btnHome.setOnClickListener(v -> setHomeMode());
        btnOutdoor.setOnClickListener(v -> setOutdoorMode());

        // Dynamic WiFi receiver
        WifiReceiver dynReceiver = new WifiReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        registerReceiver(dynReceiver, filter);
    }

    // Auto mode callbacks
    public void autoHome()     { setHomeMode(); }
    public void autoCollege()  { setCollegeMode(); }
    public void autoOutdoor()  { setOutdoorMode(); }

    // MODE FUNCTIONS
    // ==========================
// MODE FUNCTIONS (UPDATED)
// ==========================

    private void setCollegeMode() {
        enableDND();
        setManualBrightness(40);

        audioManager.setRingerMode(AudioManager.RINGER_MODE_SILENT);
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0);

        modeText.setText("Current Mode: COLLEGE (Silent)");
        Toast.makeText(this, "College Mode Activated", Toast.LENGTH_SHORT).show();
    }

    private void setHomeMode() {
        disableDND();
        setManualBrightness(60);

        audioManager.setRingerMode(AudioManager.RINGER_MODE_NORMAL);

        int midVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC) / 2;
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, midVol, 0);

        modeText.setText("Current Mode: HOME");
        Toast.makeText(this, "Home Mode Activated", Toast.LENGTH_SHORT).show();
    }

    private void setOutdoorMode() {
        disableDND();
        enableAutoBrightness();

        audioManager.setRingerMode(AudioManager.RINGER_MODE_VIBRATE);
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 1, 0);

        modeText.setText("Current Mode: OUTDOOR");
        Toast.makeText(this, "Outdoor Mode Activated", Toast.LENGTH_SHORT).show();
    }



    // Brightness utilities
    private void setManualBrightness(int value) {
        if (Settings.System.canWrite(this)) {
            Settings.System.putInt(getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);

            Settings.System.putInt(getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS, value);
        }
    }

    private void enableAutoBrightness() {
        if (Settings.System.canWrite(this)) {
            Settings.System.putInt(getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC);
        }
    }

    // DND helpers
    private void enableDND() {
        if (notificationManager.isNotificationPolicyAccessGranted()) {
            notificationManager.setInterruptionFilter(
                    NotificationManager.INTERRUPTION_FILTER_NONE);
        }
    }

    private void disableDND() {
        if (notificationManager.isNotificationPolicyAccessGranted()) {
            notificationManager.setInterruptionFilter(
                    NotificationManager.INTERRUPTION_FILTER_ALL);
        }
    }

    private void checkDndPermission() {
        if (!notificationManager.isNotificationPolicyAccessGranted()) {
            Intent intent = new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
            startActivity(intent);
        }
    }
}
