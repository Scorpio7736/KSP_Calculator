package com.example.kspcalculator.ui.suninfo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.kspcalculator.R;

public class SunInfoFragment extends Fragment {

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_sun_info, container, false);
        final ImageView bodyImage = root.findViewById(R.id.body_image);
        final TextView bodyName = root.findViewById(R.id.body_name);
        final TextView bodyDescription = root.findViewById(R.id.body_description);

        String bodyId = "kerbol";
        if (getArguments() != null) {
            bodyId = getArguments().getString("bodyId");
        }

        int imageId = getResources().getIdentifier(bodyId, "drawable", requireContext().getPackageName());
        bodyImage.setImageResource(imageId);
        bodyName.setText("Sun Name");
        bodyDescription.setText("This is the description for a sun.");

        return root;
    }
}
