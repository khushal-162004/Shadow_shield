package com.example.shadow_shield.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.fragment.app.Fragment;

import com.example.shadow_shield.R;
import com.example.shadow_shield.sos.SOSManager;

public class NotesFragment extends Fragment {

    EditText etNote;
    String secretCode = "";

    public NotesFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_notes, container, false);

        etNote = view.findViewById(R.id.etNote);

        // Load secret code
        SharedPreferences prefs =
                requireActivity().getSharedPreferences("ShadowPrefs", 0);

        secretCode = prefs.getString("SECRET_CODE", "");

        etNote.setOnEditorActionListener((v, actionId, event) -> {

            checkSecretCode();

            return false;
        });

        return view;
    }

    private void checkSecretCode() {

        String text = etNote.getText().toString().trim();

        if (!secretCode.isEmpty() && text.endsWith(secretCode)) {

            triggerSecretSOS();
        }
    }

    private void triggerSecretSOS() {

        Log.d("ShadowShield", "SECRET SOS TRIGGERED FROM NOTES");

        SOSManager.triggerSOS(requireContext());
    }
}