package com.example.fittrack;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private static final String KEY_TAB = "selected_tab";
    private static final String KEY_CATEGORY = "last_category";
    private static final String KEY_USER_NAME = "last_user_name";
    private static final String CHANNEL_ID = "fittrack_water_channel";
    private static final int NOTIF_ID = 2001;

    private int currentTabId = R.id.nav_calculator;
    private String lastCategory = "Normal";
    private String lastUserName = "";
    private BottomNavigationView bottomNav;

    private final ActivityResultLauncher<String> notifPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    sendWaterNotification();
                } else {
                    Toast.makeText(this, R.string.permission_notif_denied, Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_nav);

        if (savedInstanceState != null) {
            currentTabId = savedInstanceState.getInt(KEY_TAB, R.id.nav_calculator);
            lastCategory = savedInstanceState.getString(KEY_CATEGORY, "Normal");
            lastUserName = savedInstanceState.getString(KEY_USER_NAME, "");
        }

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            currentTabId = id;
            Fragment target;
            if (id == R.id.nav_tips) {
                target = TipsFragment.newInstance(lastCategory);
            } else if (id == R.id.nav_about) {
                target = new AboutFragment();
            } else {
                target = new CalculatorFragment();
            }
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, target)
                    .commit();
            return true;
        });

        bottomNav.setSelectedItemId(currentTabId);
    }

    public void setLastCalculation(String name, String category) {
        this.lastUserName = name;
        this.lastCategory = category;
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_TAB, currentTabId);
        outState.putString(KEY_CATEGORY, lastCategory);
        outState.putString(KEY_USER_NAME, lastUserName);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_reset) {
            showResetDialog();
            return true;
        } else if (id == R.id.action_water_reminder) {
            triggerWaterReminder();
            return true;
        } else if (id == R.id.action_about) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.about_dialog_title)
                    .setMessage(R.string.about_dialog_msg)
                    .setPositiveButton(R.string.dialog_ok, null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showResetDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.reset_dialog_title)
                .setMessage(R.string.reset_dialog_msg)
                .setPositiveButton(R.string.dialog_yes, (d, w) -> {
                    bottomNav.setSelectedItemId(R.id.nav_calculator);
                    getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragment_container, new CalculatorFragment())
                            .commit();
                })
                .setNegativeButton(R.string.dialog_no, null)
                .show();
    }

    private void triggerWaterReminder() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED) {
                sendWaterNotification();
            } else {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        } else {
            sendWaterNotification();
        }
    }

    private void sendWaterNotification() {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.water_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(getString(R.string.water_channel_desc));
            manager.createNotificationChannel(channel);
        }

        String displayName = (lastUserName == null || lastUserName.trim().isEmpty())
                ? getString(R.string.default_user_name)
                : lastUserName.trim();

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(getString(R.string.water_notif_title))
                .setContentText(getString(R.string.water_notif_msg, displayName))
                .setAutoCancel(true);

        manager.notify(NOTIF_ID, builder.build());
    }
}