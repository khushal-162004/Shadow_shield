package com.example.shadow_shield.sos;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EmergencyContactsManager {

    public static List<String> getContacts(Context context) {

        SharedPreferences prefs =
                context.getSharedPreferences("ShadowPrefs",
                        Context.MODE_PRIVATE);

        String saved =
                prefs.getString("EMERGENCY_CONTACTS", "");

        if (saved == null || saved.isEmpty())
            return new ArrayList<>();

        return Arrays.asList(saved.split(","));
    }
}