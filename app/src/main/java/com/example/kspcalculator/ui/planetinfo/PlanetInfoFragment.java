package com.example.kspcalculator.ui.planetinfo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.kspcalculator.R;
import com.example.kspcalculator.ui.bodyinfo.CelestialBodyInfoBinder;

public class PlanetInfoFragment extends Fragment {
    private static final String DEFAULT_BODY_ID = "kerbin";

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_planet_info, container, false);
        String bodyId = getArguments() != null
                ? getArguments().getString("bodyId", DEFAULT_BODY_ID)
                : DEFAULT_BODY_ID;
        CelestialBodyInfoBinder.bind(root, bodyId, DEFAULT_BODY_ID);
        return root;
    }
}
