package com.example.volumemodes;

import android.app.NotificationManager;
import android.content.Context;
import android.media.AudioManager;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

public class ModeHelper {
    private static final String TAG = "VOL";

    private static void setBrightness(Context c, int value) {
        try {
            if (Settings.System.canWrite(c)) {
                Settings.System.putInt(c.getContentResolver(),
                        Settings.System.SCREEN_BRIGHTNESS_MODE,
                        Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
                Settings.System.putInt(c.getContentResolver(),
                        Settings.System.SCREEN_BRIGHTNESS, value);
                Log.d(TAG, "Brightness set to " + value);
            } else {
                Log.d(TAG, "WRITE_SETTINGS not granted");
            }
        } catch (Exception e) {
            Log.e(TAG, "setBrightness error", e);
        }
    }

    private static void enableAutoBrightness(Context c) {
        try {
            if (Settings.System.canWrite(c)) {
                Settings.System.putInt(c.getContentResolver(),
                        Settings.System.SCREEN_BRIGHTNESS_MODE,
                        Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC);
                Log.d(TAG, "Auto brightness enabled");
            }
        } catch (Exception e) {
            Log.e(TAG, "enableAutoBrightness error", e);
        }
    }

    private static void setRingerToVibrate(Context c) {
        try {
            AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.setRingerMode(AudioManager.RINGER_MODE_VIBRATE);
                Log.d(TAG, "Ringer -> VIBRATE");
            }
        } catch (Exception e) {
            Log.e(TAG, "setRingerToVibrate error", e);
        }
    }

    public static void setCollegeMode(Context c) {
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null && nm.isNotificationPolicyAccessGranted()) {
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_NONE);
            }
            setBrightness(c, 20);
            setRingerToVibrate(c);
            Toast.makeText(c, "College Mode applied", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "College Mode applied");
        } catch (Exception e) {
            Log.e(TAG, "setCollegeMode error", e);
        }
    }

    public static void setHomeMode(Context c) {
        try {
            setBrightness(c, 35); // < 40 as you asked
            // home: reasonable sound (normal ringer but vibrate for some)
            AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
                int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                int vol = Math.min(3, max); // keep modest
                am.setStreamVolume(AudioManager.STREAM_MUSIC, vol, 0);
            }
            Toast.makeText(c, "Home Mode applied", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "Home Mode applied");
        } catch (Exception e) {
            Log.e(TAG, "setHomeMode error", e);
        }
    }

    public static void setOutdoorMode(Context c) {
        try {
            enableAutoBrightness(c);
            setRingerToVibrate(c); // you wanted vibrate for outdoor
            AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                am.setStreamVolume(AudioManager.STREAM_MUSIC, Math.max(1, max), 0);
            }
            Toast.makeText(c, "Outdoor Mode applied", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "Outdoor Mode applied");
        } catch (Exception e) {
            Log.e(TAG, "setOutdoorMode error", e);
        }
    }
}
