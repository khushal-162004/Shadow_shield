package com.example.shadow_shield;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.shadow_shield.fragments.CalculatorFragment;
import com.example.shadow_shield.fragments.NotesFragment;
import com.example.shadow_shield.sos.SOSManager;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Request required permissions
        requestRequiredPermissions();

        SharedPreferences prefs =
                getSharedPreferences("ShadowPrefs", MODE_PRIVATE);

        boolean setupComplete =
                prefs.getBoolean("IS_SETUP_COMPLETE", false);

        String secretCode =
                prefs.getString("SECRET_CODE", "");

        String contacts =
                prefs.getString("EMERGENCY_CONTACTS", "");

        // Step 1 → Disguise not selected
        if (!setupComplete) {

            startActivity(new Intent(this,
                    DisguiseSelectionActivity.class));
            finish();
            return;
        }

        // Step 2 → Secret code not set
        if (secretCode.isEmpty()) {

            startActivity(new Intent(this,
                    SecretCodeSetupActivity.class));
            finish();
            return;
        }

        // Step 3 → Emergency contacts not selected
        if (contacts.isEmpty()) {

            startActivity(new Intent(this,
                    EmergencyContactsSetupActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        String disguise =
                prefs.getString("DISGUISE_TYPE", "calculator");

        Fragment fragment;

        if ("notes".equals(disguise)) {
            fragment = new NotesFragment();
        } else {
            fragment = new CalculatorFragment();
        }

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, fragment)
                .commit();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cleanup SMS receivers when activity is destroyed
        SOSManager.cleanupReceivers(this);
    }

    // Request runtime permissions
    private void requestRequiredPermissions() {

        String[] permissions = {
                Manifest.permission.SEND_SMS,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.READ_CONTACTS
        };

        boolean permissionNeeded = false;

        for (String permission : permissions) {

            if (ContextCompat.checkSelfPermission(this, permission)
                    != PackageManager.PERMISSION_GRANTED) {

                permissionNeeded = true;
                break;
            }
        }

        if (permissionNeeded) {

            ActivityCompat.requestPermissions(
                    this,
                    permissions,
                    PERMISSION_REQUEST_CODE
            );
        }
    }
}