package com.example.myapplicationjava.User;


import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.myapplicationjava.R;
import com.example.myapplicationjava.Tools.Function.ConnectionUrl;
import com.example.myapplicationjava.Tools.Function.JsonResponseHandler;
import com.example.myapplicationjava.Tools.MyApplication;
import com.example.myapplicationjava.Tools.Function.SharedPreferencesUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public class UserInsertStratums extends AppCompatActivity {

    private EditText stratumIdInsertShow, stratumNameInsertShow, stratumProInsertShow, stratumAddInsertShow, stratumLenInsertShow;

    private Button insertStratumInfo;
    private SharedPreferencesUtils sharedPreferencesUtils;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.user_insertstratums);
        sharedPreferencesUtils = new SharedPreferencesUtils(this);

        stratumIdInsertShow = findViewById(R.id.stratumIdInsertShow);
        stratumNameInsertShow = findViewById(R.id.stratumNameInsertShow);
        stratumProInsertShow = findViewById(R.id.stratumProInsertShow);
        stratumAddInsertShow = findViewById(R.id.stratumAddInsertShow);
        stratumLenInsertShow = findViewById(R.id.stratumLenInsertShow);
        insertStratumInfo = findViewById(R.id.insertStratumInfo);
        stratumIdInsertShow.setText(sharedPreferencesUtils.getString("currentAccount", "") + new SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(new Date()));
        insertStratumInfo.setOnClickListener(v -> {
            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put("stratumId", stratumIdInsertShow.getText().toString());
                jsonObject.put("stratumName", stratumNameInsertShow.getText().toString());
                jsonObject.put("stratumLen", stratumLenInsertShow.getText().toString());
                if(!stratumAddInsertShow.getText().toString().isEmpty())  jsonObject.put("stratumAdd", stratumAddInsertShow.getText().toString());
                if(!stratumProInsertShow.getText().toString().isEmpty()) jsonObject.put("stratumPro", stratumProInsertShow.getText().toString());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            JsonObjectRequest jsonObjectRequest = getJsonObjectRequest(jsonObject);
            MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
        });

    }

    private JsonObjectRequest getJsonObjectRequest(JSONObject jsonObject) {
        String Url = new ConnectionUrl().getUrl()+"/post/insertStratum";

        return new JsonObjectRequest(Request.Method.POST, Url, jsonObject, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {
                Toast.makeText(this, "上传数据库成功", Toast.LENGTH_SHORT).show();
            }
            else {
                Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
                Toast.makeText(this, apiResponse.getErrorMessage(), Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            Log.e("HTTP Error", error.toString());
            Toast.makeText(this, error.toString(), Toast.LENGTH_SHORT).show();
        });

    }

}
