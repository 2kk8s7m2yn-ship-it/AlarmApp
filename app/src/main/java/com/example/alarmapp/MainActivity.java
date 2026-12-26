package com.example.alarmapp;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    public static final String CHANNEL_ID = "alarm_channel";
    private static final int REQUEST_CODE = 1001;

    private TimePicker timePicker;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        timePicker = findViewById(R.id.timePicker);
        statusText = findViewById(R.id.statusText);
        Button setButton = findViewById(R.id.setButton);
        Button cancelButton = findViewById(R.id.cancelButton);

        timePicker.setIs24HourView(true);
        createNotificationChannel();
        requestNotificationPermission();

        setButton.setOnClickListener(v -> setAlarm());
        cancelButton.setOnClickListener(v -> cancelAlarm());
    }

    private void createNotificationChannel() {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                getString(R.string.channel_name),
                NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription(getString(R.string.channel_description));
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(channel);
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 100);
            }
        }
    }

    private PendingIntent buildPendingIntent() {
        Intent intent = new Intent(this, AlarmReceiver.class);
        return PendingIntent.getBroadcast(this, REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /**
     * 次に鳴らす時刻を返す。今日のその時刻がもう過ぎていれば(ちょうど今も含む)、翌日の同じ時刻にする。
     */
    static Calendar nextTrigger(Calendar now, int hour, int minute) {
        Calendar cal = (Calendar) now.clone();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (!cal.after(now)) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        return cal;
    }

    private void setAlarm() {
        int hour = timePicker.getHour();
        int minute = timePicker.getMinute();
        Calendar cal = nextTrigger(Calendar.getInstance(), hour, minute);

        AlarmManager am = getSystemService(AlarmManager.class);
        am.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), buildPendingIntent());

        statusText.setText(getString(R.string.status_set, hour, minute));
        Toast.makeText(this, R.string.toast_set, Toast.LENGTH_SHORT).show();
    }

    private void cancelAlarm() {
        AlarmManager am = getSystemService(AlarmManager.class);
        am.cancel(buildPendingIntent());
        statusText.setText(R.string.status_none);
        Toast.makeText(this, R.string.toast_cancel, Toast.LENGTH_SHORT).show();
    }
}