package com.example.volumemodes;

import android.Manifest;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    // BSSID detection (NOT SSID – works on Realme/Oppo)
    public static final String HOME_BSSID = "78:32:1b:39:18:23";
    public static final String COLLEGE_BSSID = "94:bf:c4:3d:1a:1c";

    TextView modeText;
    Button btnHome, btnCollege, btnOutdoor;

    boolean notifGranted = false;
    boolean coarseGranted = false;
    boolean fineGranted = false;

    ActivityResultLauncher<String> notifLauncher;
    ActivityResultLauncher<String> coarseLauncher;
    ActivityResultLauncher<String> fineLauncher;

    public static MainActivity instance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        instance = this;

        modeText = findViewById(R.id.modeText);
        btnHome = findViewById(R.id.btnHome);
        btnCollege = findViewById(R.id.btnCollege);
        btnOutdoor = findViewById(R.id.btnOutdoor);

        initLaunchers();
        requestPermissions();

        btnHome.setOnClickListener(v -> {
            ModeHelper.setHomeMode(this);
            updateModeText("HOME (manual)");
        });

        btnCollege.setOnClickListener(v -> {
            ModeHelper.setCollegeMode(this);
            updateModeText("COLLEGE (manual)");
        });

        btnOutdoor.setOnClickListener(v -> {
            ModeHelper.setOutdoorMode(this);
            updateModeText("OUTDOOR (manual)");
        });
    }

    private void initLaunchers() {

        notifLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    notifGranted = granted;
                    maybeStartService();
                });

        coarseLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    coarseGranted = granted;
                    maybeStartService();
                });

        fineLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    fineGranted = granted;
                    maybeStartService();
                });
    }

    private void requestPermissions() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        else notifGranted = true;

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            coarseLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION);
        } else coarseGranted = true;

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            fineLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        } else fineGranted = true;

        // Brightness + DND
        if (!Settings.System.canWrite(this)) {
            Intent i = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
            i.setData(Uri.parse("package:" + getPackageName()));
            startActivity(i);
        }

        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (!nm.isNotificationPolicyAccessGranted()) {
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
        }
    }

    private void maybeStartService() {
        if (!notifGranted) return;
        if (!coarseGranted) return;
        if (!fineGranted) return;

        try {
            Intent svc = new Intent(this, AutoModeService.class);
            startForegroundService(svc);
        } catch (Exception e) {
            Toast.makeText(this, "FGS failed: " + e, Toast.LENGTH_LONG).show();
        }
    }

    public void updateModeText(String m) {
        runOnUiThread(() -> modeText.setText("Current Mode: " + m));
    }
}
