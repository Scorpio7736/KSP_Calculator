package com.example.kspcalculator.ui.placeholder1;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.kspcalculator.R;

public class Placeholder1Fragment extends Fragment {

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_placeholder1, container, false);
        final TextView textView = root.findViewById(R.id.text_placeholder1);
        textView.setText("This is placeholder 1 fragment");
        return root;
    }
}