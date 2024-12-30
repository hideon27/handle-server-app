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
import com.example.myapplicationjava.Tools.ConnectionUrl;
import com.example.myapplicationjava.Tools.JsonResponseHandler;
import com.example.myapplicationjava.Tools.MyApplication;
import com.example.myapplicationjava.Tools.SharedPreferencesUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class UserQueryStratumsView extends AppCompatActivity {

    private EditText StratumIdShow,StratumNameShow,StratumLenShow,StratumAddShow,StratumProShow,StratumIntegrityShow,StratumCreateTimeShow;
    //private ImageView imageView;
    private boolean isChange = false;

    private String currentAccount,oldStratumId;

    private Button changeInfo, saveInfo, deleteInfo;

    private SharedPreferencesUtils sharedPreferencesUtils;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sharedPreferencesUtils = new SharedPreferencesUtils(this);
        EdgeToEdge.enable(this);
        setContentView(R.layout.user_querystratums_view);
        String stratumId = Objects.requireNonNull(getIntent().getExtras()).getString("stratumId");
        oldStratumId = stratumId;
        // 初始化currentAccount
        currentAccount = sharedPreferencesUtils.getString("currentAccount", "");


        StratumIdShow = findViewById(R.id.stratumIdShow);
        StratumNameShow = findViewById(R.id.stratumNameShow);
        StratumLenShow = findViewById(R.id.stratumLenShow);
        StratumAddShow = findViewById(R.id.stratumAddShow);
        StratumProShow = findViewById(R.id.stratumProShow);
        StratumIntegrityShow = findViewById(R.id.stratumIntegrityShow);
        StratumCreateTimeShow = findViewById(R.id.stratumCreateTimeShow);

        changeInfo = findViewById(R.id.changeStratumInfo);
        saveInfo = findViewById(R.id.saveStratumInfo);
        deleteInfo = findViewById(R.id.deleteStratumInfo);


        String Url = new ConnectionUrl().getUrl()+"/change/showStratumInfo?stratumId=" + stratumId;


        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, Url, null, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {
                try {
                    JSONObject jsonObject = apiResponse.getData().getJSONArray("result").getJSONObject(0);
                    StratumIdShow.setText(jsonObject.getString("stratumId"));
                    StratumNameShow.setText(jsonObject.getString("stratumName"));
                    StratumLenShow.setText(jsonObject.getString("stratumLen"));
                    StratumAddShow.setText(jsonObject.getString("stratumAdd"));
                    StratumProShow.setText(jsonObject.getString("stratumPro"));
                    StratumIntegrityShow.setText(jsonObject.getString("integrity"));
                    StratumCreateTimeShow.setText(jsonObject.getString("createTime"));
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } else {
                Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
                Toast.makeText(this, apiResponse.getErrorMessage(), Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            Log.e("HTTP Error", error.toString());
            Toast.makeText(this, error.toString(), Toast.LENGTH_SHORT).show();
        });

        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
        changeInfo.setOnClickListener(v -> changInfoMethod());
        saveInfo.setOnClickListener(v -> saveInfoMethod());
        deleteInfo.setOnClickListener(v -> deleteInfoMethod());
//        insertInfo.setOnClickListener(v -> insertInfoMethod());
    }



    public void changInfoMethod() {
        isUpBySelf();
    }

    public void saveInfoMethod() {
        if (!isChange) return;

        //String Url = "http://118.178.138.167:3000/change/updateSubmit";
        String Url = new ConnectionUrl().getUrl()+"/change/updateSubmitStratum";

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("oldStratumId", oldStratumId);
            jsonObject.put("stratumId", StratumIdShow.getText().toString().trim());
            jsonObject.put("stratumName", StratumNameShow.getText().toString().trim());
            jsonObject.put("stratumLen", StratumLenShow.getText().toString().trim());
            jsonObject.put("stratumAdd", StratumAddShow.getText().toString().trim());
            jsonObject.put("stratumPro", StratumProShow.getText().toString().trim());
            jsonObject.put("stratumIntegrity", StratumIntegrityShow.getText().toString().trim());
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, Url, jsonObject, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if(apiResponse.isSuccess()){
                Toast.makeText(this, "修改成功！", Toast.LENGTH_SHORT).show();
                // 可修改部分
                StratumIdShow.setFocusable(false);
                StratumNameShow.setFocusable(false);
                StratumLenShow.setFocusable(false);
                StratumAddShow.setFocusable(false);
                StratumProShow.setFocusable(false);
                StratumIntegrityShow.setFocusable(false);
                isChange = false;
            }
            else {
                Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
                Toast.makeText(this, apiResponse.getErrorMessage(), Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            Log.e("HTTP Error", error.toString());
            Toast.makeText(this, error.toString(), Toast.LENGTH_SHORT).show();
        });

        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
    }

    public void deleteInfoMethod() {

        if (isChange) return;
        String token = sharedPreferencesUtils.getString("token", "");

        String Url = new ConnectionUrl().getUrl()+"/change/deleteStratum";

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("stratumId", StratumIdShow.getText().toString().trim());
//            jsonObject.put("currentAccount", currentAccount);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, Url, jsonObject, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if(apiResponse.isSuccess()){
                Toast.makeText(this, "删除成功！", Toast.LENGTH_SHORT).show();
                finish();
            }
            else {
                Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
                Toast.makeText(this, apiResponse.getErrorMessage(), Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            Log.e("HTTP Error", error.toString());
            Toast.makeText(this, error.toString(), Toast.LENGTH_SHORT).show();
        }) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };
        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);

    }

    public void isUpBySelf(){
        Toast.makeText(this, "请修改！ 用户:"+ currentAccount, Toast.LENGTH_SHORT).show();
        oldStratumId = StratumIdShow.getText().toString().trim();
        isChange = true;
        StratumIdShow.setFocusableInTouchMode(true);
        StratumNameShow.setFocusableInTouchMode(true);
        StratumLenShow.setFocusableInTouchMode(true);
        StratumAddShow.setFocusableInTouchMode(true);
        StratumProShow.setFocusableInTouchMode(true);
        StratumIntegrityShow.setFocusableInTouchMode(true);

    }


//    public void insertInfoMethod(){
//
//        String Url = new ConnectionUrl().getUrl()+"/post/insertStratum";
//        JSONObject jsonObject = new JSONObject();
//        try {
//            jsonObject.put("stratumId", StratumIdShow.getText().toString().trim());
//            jsonObject.put("stratumName", StratumNameShow.getText().toString().trim());
//            jsonObject.put("stratumLen", StratumLenShow.getText().toString().trim());
//            jsonObject.put("stratumAdd", StratumAddShow.getText().toString().trim());
//            jsonObject.put("stratumPro", StratumProShow.getText().toString().trim());
//        } catch (JSONException e) {
//            throw new RuntimeException(e);
//        }
//        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, Url, jsonObject, response -> {
//            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
//            if(apiResponse.isSuccess()){
//                Toast.makeText(this, "插入成功！", Toast.LENGTH_SHORT).show();
//            }
//            else {
//                Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
//                Toast.makeText(this, apiResponse.getErrorMessage(), Toast.LENGTH_SHORT).show();
//            }
//        }, error -> {
//            Log.e("HTTP Error", error.toString());
//            Toast.makeText(this, error.toString(), Toast.LENGTH_SHORT).show();
//        });
//        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
//    }

}