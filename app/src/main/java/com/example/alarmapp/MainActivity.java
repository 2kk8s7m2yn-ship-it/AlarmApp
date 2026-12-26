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
import java.util.Locale;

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
                "アラーム",
                NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription("設定した時刻に通知します");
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

    private void setAlarm() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, timePicker.getHour());
        cal.set(Calendar.MINUTE, timePicker.getMinute());
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }

        AlarmManager am = getSystemService(AlarmManager.class);
        am.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), buildPendingIntent());

        statusText.setText(String.format(Locale.JAPAN,
                "%02d:%02d にセット済み", timePicker.getHour(), timePicker.getMinute()));
        Toast.makeText(this, "アラームをセットしました", Toast.LENGTH_SHORT).show();
    }

    private void cancelAlarm() {
        AlarmManager am = getSystemService(AlarmManager.class);
        am.cancel(buildPendingIntent());
        statusText.setText("未設定");
        Toast.makeText(this, "解除しました", Toast.LENGTH_SHORT).show();
    }
}