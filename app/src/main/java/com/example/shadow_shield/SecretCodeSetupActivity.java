package com.example.shadow_shield;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputFilter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SecretCodeSetupActivity extends AppCompatActivity {

    private EditText etCode;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_secret_code_setup);

        etCode = findViewById(R.id.etCode);
        btnSave = findViewById(R.id.btnSave);

        // Limit input to 4 digits
        etCode.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});

        btnSave.setOnClickListener(v -> saveSecretCode());
    }

    private void saveSecretCode() {

        String code = etCode.getText().toString().trim();

        if (code.length() != 4) {
            Toast.makeText(this, "Enter a valid 4-digit code", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("ShadowPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("SECRET_CODE", code);
        editor.apply();

        Toast.makeText(this, "Secret code set successfully", Toast.LENGTH_SHORT).show();

        // Go to main disguised app
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}