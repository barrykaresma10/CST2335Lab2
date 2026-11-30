package com.example.cst2335lab2;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

public class DetailsFragment extends Fragment {

    public DetailsFragment() {
        // Required empty public constructor
    }

    public static DetailsFragment newInstance(
            String name, String height, String mass) {

        DetailsFragment fragment = new DetailsFragment();

        Bundle args = new Bundle();
        args.putString("name", name);
        args.putString("height", height);
        args.putString("mass", mass);

        fragment.setArguments(args);

        return fragment;
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_details,
                container,
                false);

        TextView name = view.findViewById(
                R.id.characterName);

        TextView height = view.findViewById(
                R.id.characterHeight);

        TextView mass = view.findViewById(
                R.id.characterMass);

        Bundle args = getArguments();

        if (args != null) {
            name.setText(args.getString("name"));
            height.setText(args.getString("height"));
            mass.setText(args.getString("mass"));
        }

        return view;
    }
}