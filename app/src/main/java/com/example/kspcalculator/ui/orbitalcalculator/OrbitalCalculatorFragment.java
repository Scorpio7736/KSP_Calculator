package com.example.kspcalculator.ui.orbitalcalculator;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.kspcalculator.R;

public class OrbitalCalculatorFragment extends Fragment {

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_orbital_calculator, container, false);
        final TextView textView = root.findViewById(R.id.text_orbital_calculator);
        textView.setText("This is orbital calculator fragment");
        return root;
    }
}