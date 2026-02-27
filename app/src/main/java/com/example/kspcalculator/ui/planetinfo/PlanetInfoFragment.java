package com.example.kspcalculator.ui.planetinfo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.kspcalculator.R;

public class PlanetInfoFragment extends Fragment {

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_planet_info, container, false);
        final ImageView bodyImage = root.findViewById(R.id.body_image);
        final TextView bodyName = root.findViewById(R.id.body_name);
        final TextView bodyDescription = root.findViewById(R.id.body_description);

        String bodyId = "kerbin";
        if (getArguments() != null) {
            bodyId = getArguments().getString("bodyId");
        }

        int imageId = getResources().getIdentifier(bodyId, "drawable", requireContext().getPackageName());
        bodyImage.setImageResource(imageId);
        bodyName.setText("Planet Name");
        bodyDescription.setText("This is the description for a planet.");

        return root;
    }
}
