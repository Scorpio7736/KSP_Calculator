package com.example.kspcalculator.ui.planetinfo;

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

public class PlanetInfoFragment extends Fragment {

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_planet_info, container, false);
        final TextView textView = root.findViewById(R.id.text_planet_info);
        textView.setText("This is planet info fragment");
        return root;
    }
}