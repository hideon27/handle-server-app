package com.example.myapplicationjava;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.myapplicationjava.tools.JsonResponseHandler;
import com.example.myapplicationjava.tools.MyApplication;

import org.json.JSONException;
import org.json.JSONObject;

public class Login extends AppCompatActivity {

    EditText usernameEditText, passwordEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);

        usernameEditText = findViewById(R.id.user_name);
        passwordEditText = findViewById(R.id.user_password);    //获取账号密码

        Button Login = findViewById(R.id.bt_login);
        Button register = findViewById(R.id.bt_register);   //登录注册按钮
        Button adminLogin = findViewById(R.id.adminLogin);  //管理员登录按钮


        Login.setOnClickListener(v -> loginUser(true));
        register.setOnClickListener(v -> {
            Intent intent = new Intent(com.example.myapplicationjava.Login.this, register.class);
            startActivity(intent);
        });     //登录和注册按钮监听
        adminLogin.setOnClickListener(v-> loginUser(false));
    }

    private void loginUser(boolean isUser) {
        String username = usernameEditText.getText().toString();
        String password = passwordEditText.getText().toString();
        // 构建JSON对象
        JSONObject userJson = new JSONObject();
        try {
            userJson.put("username", username);
            userJson.put("password", password);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // 创建请求队列
        JsonObjectRequest jsonObjectRequest = getJsonObjectRequest(userJson,isUser,username);

        // 将请求添加到请求队列
        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
    }

    @NonNull
    private JsonObjectRequest getJsonObjectRequest(JSONObject userJson ,boolean isUser,String currentAccount) {
        //String loginUrl = "http://118.178.138.167:3000/post/login"; // 您的登录API URL
        String loginUrl = new ConnectionUrl().getUrl()+"/post/login";
        //String loginUrlAdmin = "http://118.178.138.167:3000/post/login"; // 您的登录API URL
        String loginUrlAdmin = new ConnectionUrl().getUrl()+"/post/adminLogin";
        // 创建JSON请求
        if (isUser){
        return new JsonObjectRequest(Request.Method.POST, loginUrl, userJson,
            response -> {
                // 处理登录成功的响应
                String token = null;
                JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
                if (apiResponse.isSuccess()) {
                    // 如果成功，获取 token
                    try {
                        token = apiResponse.getData().getString("token");
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    saveTokenTOSharedPreferences(token, currentAccount);
                    Toast.makeText(this, "登录成功", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, FunctionSelectActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    //200的登录失败处理
                    Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
                    Toast.makeText(this, apiResponse.getErrorMessage(), Toast.LENGTH_SHORT).show();
                }
            }, error -> {
//                String errorMessage = "登录失败：";
//                if (error.networkResponse != null) {
//                    try {
//                        // 尝试从错误响应体中解析JSON
//                        String responseBody = new String(error.networkResponse.data, StandardCharsets.UTF_8);
//                        JSONObject errorObject = new JSONObject(responseBody);
//                        // 获取服务器返回的错误消息
//                        errorMessage += errorObject.getString("message");
//                    } catch (JSONException e) {
//                        // 如果解析JSON失败或字符编码问题
//                        errorMessage += "无法解析错误消息";
//                    }
//                } else {
//                    // 如果没有网络响应体，使用VolleyError的消息
//                    errorMessage += ": " + error.getMessage();
//                }
                Log.e("HTTP Error", error.toString());
                Toast.makeText(this, error.toString(), Toast.LENGTH_SHORT).show();
        });}

        else{
        return new JsonObjectRequest(Request.Method.POST, loginUrlAdmin, userJson,
                response -> {
                    String token = null;
                    JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
                    if (apiResponse.isSuccess()) {
                        try {
                            token = apiResponse.getData().getString("token");
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        saveTokenTOSharedPreferences(token, currentAccount);
                        Toast.makeText(this, "登录成功", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(this, AdminQueryUsers.class);
                        startActivity(intent);
                        finish();
                    } else {
                        //200的登录失败处理
                        Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
                        Toast.makeText(this, apiResponse.getErrorMessage(), Toast.LENGTH_SHORT).show();
                    }

                }, error -> {
            Log.e("HTTP Error", error.toString());
            Toast.makeText(this, error.toString(), Toast.LENGTH_SHORT).show();
        });}


    }
    public void saveTokenTOSharedPreferences(String token, String currentAccount) {
        SharedPreferences sharedPreferences = getSharedPreferences("MyApplicationJava", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("token", token);
        editor.putString("currentAccount", currentAccount);
        editor.apply();
    }


}