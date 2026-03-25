package com.example.shadow_shield;

import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class DisguiseSelectionActivity extends AppCompatActivity {

    CardView calculatorOption, notesOption;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_disguise_selection);

        calculatorOption = findViewById(R.id.calculatorOption);
        notesOption = findViewById(R.id.notesOption);

        calculatorOption.setOnClickListener(v -> {
            changeAppIcon("calculator");
            selectDisguise("calculator");
        });

        notesOption.setOnClickListener(v -> {
            changeAppIcon("notes");
            selectDisguise("notes");
        });
    }

    private void selectDisguise(String type) {

        SharedPreferences prefs = getSharedPreferences("ShadowPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("DISGUISE_TYPE", type);
        editor.putBoolean("IS_SETUP_COMPLETE", true);
        editor.apply();

        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void changeAppIcon(String type) {

        PackageManager pm = getPackageManager();

        ComponentName calculatorAlias = new ComponentName(this,
                "com.example.shadow_shield.CalculatorAlias");

        ComponentName notesAlias = new ComponentName(this,
                "com.example.shadow_shield.NotesAlias");

        if (type.equals("calculator")) {

            pm.setComponentEnabledSetting(
                    calculatorAlias,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP);

            pm.setComponentEnabledSetting(
                    notesAlias,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP);

        } else {

            pm.setComponentEnabledSetting(
                    calculatorAlias,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP);

            pm.setComponentEnabledSetting(
                    notesAlias,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP);
        }
    }
}