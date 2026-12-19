package com.example.kspcalculator.ui.solarsystem;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kspcalculator.R;
import com.example.kspcalculator.data.CelestialBodyDataProvider;
import com.example.kspcalculator.model.Celestial_Body;
import com.example.kspcalculator.model.Moon;
import com.example.kspcalculator.model.Planet;
import com.example.kspcalculator.model.Sun;
import com.example.kspcalculator.model.Suns;

import java.util.ArrayList;
import java.util.List;

public class SolarSystemListFragment extends Fragment implements CelestialBodyAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private CelestialBodyAdapter adapter;
    private NavController navController;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_solar_system_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        navController = Navigation.findNavController(view);

        AutoCompleteTextView dropdown = view.findViewById(R.id.solar_system_dropdown);
        recyclerView = view.findViewById(R.id.celestial_body_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        List<String> sunNames = new ArrayList<>();
        for (Suns sun : Suns.values()) {
            sunNames.add(sun.name());
        }

        ArrayAdapter<String> dropdownAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, sunNames);
        dropdown.setAdapter(dropdownAdapter);

        dropdown.setOnItemClickListener((parent, view1, position, id) -> {
            Suns selectedSun = Suns.values()[position];
            List<Celestial_Body> celestialBodies = CelestialBodyDataProvider.getCelestialBodies(selectedSun);
            adapter = new CelestialBodyAdapter(celestialBodies);
            adapter.setOnItemClickListener(this);
            recyclerView.setAdapter(adapter);
        });

        // Automatically select the first sun in the list
        if (!sunNames.isEmpty()) {
            dropdown.setText(sunNames.get(0), false);
            Suns selectedSun = Suns.values()[0];
            List<Celestial_Body> celestialBodies = CelestialBodyDataProvider.getCelestialBodies(selectedSun);
            adapter = new CelestialBodyAdapter(celestialBodies);
            adapter.setOnItemClickListener(this);
            recyclerView.setAdapter(adapter);
        }
    }

    @Override
    public void onItemClick(Celestial_Body celestialBody) {
        Bundle bundle = new Bundle();
        bundle.putString("bodyId", celestialBody.getName().toLowerCase());
        if (celestialBody instanceof Sun) {
            navController.navigate(R.id.action_nav_planet_info_to_nav_sun_info, bundle);
        } else if (celestialBody instanceof Planet) {
            navController.navigate(R.id.action_nav_planet_info_to_nav_planet_info_details, bundle);
        } else if (celestialBody instanceof Moon) {
            navController.navigate(R.id.action_nav_planet_info_to_nav_moon_info, bundle);
        }
    }
}
