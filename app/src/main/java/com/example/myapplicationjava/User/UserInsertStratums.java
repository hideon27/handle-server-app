package com.example.myapplicationjava.User;


import android.content.Intent;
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
import com.example.myapplicationjava.Tools.ConnectionUrl;
import com.example.myapplicationjava.Tools.JsonResponseHandler;
import com.example.myapplicationjava.Tools.MyApplication;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;


public class UserInsertStratums extends AppCompatActivity {

    private EditText stratumIdInsertShow, stratumNameInsertShow, stratumProInsertShow, stratumAddInsertShow, stratumLenInsertShow;

    private Button insertStratumInfo;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.user_insertstratums);

        stratumIdInsertShow = findViewById(R.id.stratumIdInsertShow);
        stratumNameInsertShow = findViewById(R.id.stratumNameInsertShow);
        stratumProInsertShow = findViewById(R.id.stratumProInsertShow);
        stratumAddInsertShow = findViewById(R.id.stratumAddInsertShow);
        stratumLenInsertShow = findViewById(R.id.stratumLenInsertShow);
        insertStratumInfo = findViewById(R.id.insertStratumInfo);
        insertStratumInfo.setOnClickListener(v -> {
            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put("stratumId", stratumIdInsertShow.getText().toString());
                jsonObject.put("stratumName", stratumNameInsertShow.getText().toString());
                jsonObject.put("stratumPro", stratumProInsertShow.getText().toString());
                jsonObject.put("stratumAdd", stratumAddInsertShow.getText().toString());
                jsonObject.put("stratumLen", stratumLenInsertShow.getText().toString());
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
//                Intent intent = new Intent(this, UserFunctionSelect.class);
//                startActivity(intent);
//                finish(); // 关闭当前页面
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
