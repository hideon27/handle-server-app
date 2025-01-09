package com.example.myapplicationjava.Admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplicationjava.R;

public class AdminQueryUsers extends AppCompatActivity {
    private EditText accountEditText, numEditText, nameEditText, sexEditText, telEditText,enEditText;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_queryusers);
        accountEditText = findViewById(R.id.AccountEditText);
        numEditText = findViewById(R.id.NumEditText);
        nameEditText = findViewById(R.id.NameEditText);
        sexEditText = findViewById(R.id.SexEditText);
        telEditText = findViewById(R.id.TelEditText);
        enEditText = findViewById(R.id.ENEditText);
        Button select = findViewById(R.id.selectUsers);
        select.setOnClickListener(v -> {
            String u_account = accountEditText.getText().toString().trim();
            String u_num = numEditText.getText().toString().trim();
            String u_name = nameEditText.getText().toString().trim();
            String u_sex = sexEditText.getText().toString().trim();
            String u_tel = telEditText.getText().toString().trim();
            String u_en = enEditText.getText().toString().trim();

            Intent intent = new Intent(this, AdminQueryUsersResults.class);
            intent.putExtra("u_account", u_account);
            intent.putExtra("u_num", u_num);
            intent.putExtra("u_name", u_name);
            intent.putExtra("u_sex", u_sex);
            intent.putExtra("u_tel", u_tel);
            intent.putExtra("u_en", u_en);
            startActivity(intent);
        });
    }
}
