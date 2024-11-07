package com.example.myapplicationjava.main_ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import com.example.myapplicationjava.R;
import com.example.myapplicationjava.selectResult;


public class Fragment_file extends Fragment {

    private View root;
    private EditText sidEditText, startEditText, endEditText, depthEditText, typeEditText;

    public Fragment_file() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        if (root == null) {
            root = inflater.inflate(R.layout.fragment_file, container, false);
        }


        sidEditText = root.findViewById(R.id.SidEditText);
        startEditText = root.findViewById(R.id.StartEditText);
        endEditText = root.findViewById(R.id.EndEditText);
        depthEditText = root.findViewById(R.id.DepthEditText);
        typeEditText = root.findViewById(R.id.TypeEditText);

        Button select = root.findViewById(R.id.select);
        select.setOnClickListener(v -> selectRun());

        return root;

    }

    private double getDouble(String s) {
        if (s.isEmpty()) {
            return -1.0;
        }
        return Double.parseDouble(s);
    }

    private void selectRun() {
        String image_sid = sidEditText.getText().toString().trim();
        double ima_start = getDouble(startEditText.getText().toString().trim());
        double ima_end = getDouble(endEditText.getText().toString().trim());
        double ima_depth = getDouble(depthEditText.getText().toString().trim());
        String s_type = typeEditText.getText().toString().trim();

        Intent intent = new Intent(requireActivity(), selectResult.class);
        intent.putExtra("imageSid", image_sid);
        intent.putExtra("imageStart", ima_start);
        intent.putExtra("imageEnd", ima_end);
        intent.putExtra("imageDepth", ima_depth);
        intent.putExtra("imageType", s_type);

        startActivity(intent);

    }

}