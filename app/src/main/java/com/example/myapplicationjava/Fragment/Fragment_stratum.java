package com.example.myapplicationjava.Fragment;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.myapplicationjava.R;
import com.example.myapplicationjava.User.UserQueryStratumsResult;


public class Fragment_stratum extends Fragment {

    private View root;
    private EditText stratumSearchIdEditText,stratumSearchNameEditText,stratumSearchLenEditText,stratumSearchAddEditText,stratumSearchProEditText,stratumSearchIntegrityEditText;
    private String stratumId,stratumName,stratumLen,stratumAdd,stratumPro,stratumIntegrity;

    public Fragment_stratum() {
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
            root = inflater.inflate(R.layout.user_fragment_stratum, container, false);
        }

        TextView selectText = root.findViewById(R.id.selectText);
        String text = selectText.getText().toString();
        SpannableString spannableString = new SpannableString(text);
        int startIndex = text.indexOf("岩柱");
        int endIndex = startIndex + "岩柱".length();
        // 设置加粗样式，Typeface.BOLD 表示加粗
        StyleSpan boldSpan = new StyleSpan(Typeface.BOLD);
        spannableString.setSpan(boldSpan, startIndex, endIndex, SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE);
        selectText.setText(spannableString);


        stratumSearchIdEditText = root.findViewById(R.id.stratumSearchIdEditText);
        stratumSearchNameEditText = root.findViewById(R.id.stratumSearchNameEditText);
        stratumSearchLenEditText = root.findViewById(R.id.stratumSearchLenEditText);
        stratumSearchAddEditText = root.findViewById(R.id.stratumSearchAddEditText);
        stratumSearchProEditText = root.findViewById(R.id.stratumSearchProEditText);
        stratumSearchIntegrityEditText = root.findViewById(R.id.stratumSearchIntegrityEditText);

        Button searchSelect = root.findViewById(R.id.stratumSearchSearch);
        //todo: 演示先删除
        searchSelect.setOnClickListener(v -> selectRun());
        return root;
    }

    private double getDouble(String s) {
        if (s.isEmpty()) {
            return -1.0;
        }
        return Double.parseDouble(s);
    }

    private void selectRun() {
        String stratumId = stratumSearchIdEditText.getText().toString().trim();
        String stratumName = stratumSearchNameEditText.getText().toString().trim();
        String stratumLen = stratumSearchLenEditText.getText().toString().trim();
        String stratumAdd = stratumSearchAddEditText.getText().toString().trim();
        String stratumPro = stratumSearchProEditText.getText().toString().trim();
        String stratumIntegrity = stratumSearchIntegrityEditText.getText().toString().trim();

        Intent intent = new Intent(requireActivity(), UserQueryStratumsResult.class);
        intent.putExtra("stratumId", stratumId);
        intent.putExtra("stratumName", stratumName);
        intent.putExtra("stratumLen", stratumLen);
        intent.putExtra("stratumAdd", stratumAdd);
        intent.putExtra("stratumPro", stratumPro);
        intent.putExtra("stratumIntegrity", stratumIntegrity);

        startActivity(intent);
    }

}