package com.example.shadow_shield.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.shadow_shield.R;
import com.example.shadow_shield.sos.SOSManager;

public class CalculatorFragment extends Fragment {

    private TextView tvDisplay;

    private String input = "";
    private String secretCode = "";

    public CalculatorFragment() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_calculator, container, false);

        tvDisplay = view.findViewById(R.id.tvDisplay);
        GridLayout grid = view.findViewById(R.id.gridButtons);

        // Load secret code from SharedPreferences
        SharedPreferences prefs =
                requireActivity().getSharedPreferences("ShadowPrefs", 0);

        secretCode = prefs.getString("SECRET_CODE", "");

        // Attach click listeners to all buttons
        for (int i = 0; i < grid.getChildCount(); i++) {

            Button btn = (Button) grid.getChildAt(i);

            btn.setOnClickListener(v -> handleInput(btn.getText().toString()));
        }

        return view;
    }

    private void handleInput(String value) {

        if (value.equals("C")) {

            input = "";
            tvDisplay.setText("0");
            return;
        }

        if (value.equals("=")) {

            // SECRET SOS TRIGGER
            if (!secretCode.isEmpty() && input.equals(secretCode)) {

                triggerSecretSOS();

                input = "";
                tvDisplay.setText("0");
                return;
            }

            // Normal calculator evaluation
            try {

                double result = simpleEvaluate(input);

                tvDisplay.setText(String.valueOf(result));

                input = "";

            } catch (Exception e) {

                tvDisplay.setText("Error");

                input = "";
            }

            return;
        }

        // Append number/operator
        input += value;

        tvDisplay.setText(input);
    }

    private void triggerSecretSOS() {

        Log.d("ShadowShield", "SECRET SOS TRIGGERED");

        // Trigger actual SOS system
        SOSManager.triggerSOS(requireContext());
    }

    // Simple calculator evaluation (basic operations only)
    private double simpleEvaluate(String expression) {

        if (expression.contains("+")) {

            String[] parts = expression.split("\\+");
            return Double.parseDouble(parts[0]) + Double.parseDouble(parts[1]);

        } else if (expression.contains("-")) {

            String[] parts = expression.split("\\-");
            return Double.parseDouble(parts[0]) - Double.parseDouble(parts[1]);

        } else if (expression.contains("*")) {

            String[] parts = expression.split("\\*");
            return Double.parseDouble(parts[0]) * Double.parseDouble(parts[1]);

        } else if (expression.contains("/")) {

            String[] parts = expression.split("\\/");
            return Double.parseDouble(parts[0]) / Double.parseDouble(parts[1]);
        }

        return Double.parseDouble(expression);
    }
}