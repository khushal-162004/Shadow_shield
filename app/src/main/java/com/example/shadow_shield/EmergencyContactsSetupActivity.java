package com.example.shadow_shield;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.util.ArrayList;
import java.util.Locale;

public class EmergencyContactsSetupActivity extends AppCompatActivity {

    ListView listView;
    Button btnSave;
    EditText etSearch;

    ArrayList<String> contactNames = new ArrayList<>();
    ArrayList<String> contactNumbers = new ArrayList<>();
    ArrayList<String> filteredNames = new ArrayList<>();
    ArrayList<String> filteredNumbers = new ArrayList<>();
    
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_contacts);

        listView = findViewById(R.id.listContacts);
        btnSave = findViewById(R.id.btnSaveContacts);
        etSearch = findViewById(R.id.etSearchContacts);

        // Ask permission
        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.READ_CONTACTS},
                1
        );

        loadContacts();

        btnSave.setOnClickListener(v -> saveSelectedContacts());
        
        // Add search functionality
        setupSearchFilter();
    }
    
    private void setupSearchFilter() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterContacts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    
    private void filterContacts(String searchText) {
        filteredNames.clear();
        filteredNumbers.clear();
        
        String searchLower = searchText.toLowerCase(Locale.getDefault());
        
        if (searchLower.isEmpty()) {
            // Show all contacts if search is empty
            filteredNames.addAll(contactNames);
            filteredNumbers.addAll(contactNumbers);
        } else {
            // Filter contacts by name or number
            for (int i = 0; i < contactNames.size(); i++) {
                String name = contactNames.get(i).toLowerCase(Locale.getDefault());
                String number = contactNumbers.get(i).toLowerCase(Locale.getDefault());
                
                if (name.contains(searchLower) || number.contains(searchLower)) {
                    filteredNames.add(contactNames.get(i));
                    filteredNumbers.add(contactNumbers.get(i));
                }
            }
        }
        
        // Update the adapter with filtered results
        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_multiple_choice,
                filteredNames);
        
        listView.setAdapter(adapter);
    }

    private void loadContacts() {

        ContentResolver resolver = getContentResolver();

        Cursor cursor = resolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                null, null, null, null
        );

        if (cursor == null) return;

        while (cursor.moveToNext()) {

            String name = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));

            String number = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                            ContactsContract.CommonDataKinds.Phone.NUMBER));

            contactNames.add(name + " - " + number);
            contactNumbers.add(number);
        }

        cursor.close();
        
        // Initialize filtered lists with all contacts
        filteredNames.addAll(contactNames);
        filteredNumbers.addAll(contactNumbers);

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_multiple_choice,
                filteredNames);

        listView.setAdapter(adapter);
    }

    private void saveSelectedContacts() {

        StringBuilder selectedNumbers = new StringBuilder();

        for (int i = 0; i < listView.getCount(); i++) {

            if (listView.isItemChecked(i)) {
                // Use filteredNumbers since that's what's displayed
                selectedNumbers.append(filteredNumbers.get(i)).append(",");
            }
        }

        if (selectedNumbers.length() == 0) {
            Toast.makeText(this,
                    "Please select at least one contact",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs =
                getSharedPreferences("ShadowPrefs", MODE_PRIVATE);

        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("EMERGENCY_CONTACTS", selectedNumbers.toString());
        editor.apply();

        Toast.makeText(this,
                "Emergency contacts saved",
                Toast.LENGTH_SHORT).show();

        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}