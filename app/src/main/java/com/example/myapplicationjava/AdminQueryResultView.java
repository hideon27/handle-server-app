package com.example.myapplicationjava;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.JsonRequest;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.example.myapplicationjava.tools.JsonResponseHandler;
import com.example.myapplicationjava.tools.MyAdapterUser;
import com.example.myapplicationjava.tools.MyApplication;
import com.example.myapplicationjava.tools.UserInfo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class AdminQueryResultView extends AppCompatActivity {

    private EditText accountShow, numShow, passwordShow, nameShow, sexShow, idShow, emailShow, telShow,etNameShow;
    //private ImageView imageView;
    private boolean isChange = false;

    private String currentAccount = "",oldAccount="";
    private Button changeInfo, saveInfo, deleteInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.admin_queryusers_view);

        String account = Objects.requireNonNull(getIntent().getExtras()).getString("account");  //获取账户名称
        // 初始化currentAccount
        SharedPreferences sharedPreferences = getSharedPreferences("MyApplicationJava", MODE_PRIVATE);
        currentAccount = sharedPreferences.getString("currentAccount", "");

        accountShow = findViewById(R.id.accountShow);
        numShow = findViewById(R.id.numShow);
        passwordShow = findViewById(R.id.passwordShow);
        nameShow = findViewById(R.id.nameShow);
        sexShow = findViewById(R.id.sexShow);
        idShow = findViewById(R.id.idShow);
        emailShow = findViewById(R.id.emailShow);
        telShow = findViewById(R.id.telShow);
        etNameShow = findViewById(R.id.etNameShow);

        changeInfo = findViewById(R.id.changeUserInfo);
        saveInfo = findViewById(R.id.saveUserInfo);
        deleteInfo = findViewById(R.id.deleteUserInfo);


        //String Url = "http://118.178.138.167:3000/change/showImageInfo?imageName=" + pictureName;
        String Url = new ConnectionUrl().getUrl()+"/change/showUserInfo?u_account=" + account;


        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, Url, null, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {
                try {
                    JSONObject jsonObject = apiResponse.getData().getJSONArray("result").getJSONObject(0);
                    String account1 = jsonObject.getString("u_account");
                    oldAccount = account1;
                    String num1 = jsonObject.getString("u_num");
                    String password1 = jsonObject.getString("u_password");
                    String name1 = jsonObject.getString("u_name");
                    String sex1 = jsonObject.getString("u_sex");
                    String id1 = jsonObject.getString("u_id");
                    String email1 = jsonObject.getString("u_email");
                    String tel1 = jsonObject.getString("u_tel");
                    String etName1 = jsonObject.getString("u_et_name");
                    accountShow.setText(account1);
                    numShow.setText(num1);
                    passwordShow.setText(password1);
                    nameShow.setText(name1);
                    sexShow.setText(sex1);
                    idShow.setText(id1);
                    emailShow.setText(email1);
                    telShow.setText(tel1);
                    etNameShow.setText(etName1); //展示好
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

//        StringRequest stringRequest = new StringRequest(Request.Method.GET, Url, response -> {
//
//            JSONArray jsonArray;
//            JSONObject jsonObject;
//
//            String account1, num1, password1, name1, sex1, id1, email1, tel1, etName1;
//
//            try {
//                jsonArray = new JSONArray(response);
//                jsonObject = jsonArray.getJSONObject(0);
//                account1 = jsonObject.getString("u_account");
//                oldAccount = account1;
//                num1 = jsonObject.getString("u_num");
//                password1 = jsonObject.getString("u_password");
//                name1 = jsonObject.getString("u_name");
//                sex1 = jsonObject.getString("u_sex");
//
//
//                Log.e("11", sex1);
//                id1 = jsonObject.getString("u_id");
//                email1 = jsonObject.getString("u_email");
//                tel1 = jsonObject.getString("u_tel");
//                etName1 = jsonObject.getString("u_et_name");
//
//                accountShow.setText(account1);
//                numShow.setText(num1);
//                passwordShow.setText(password1);
//                nameShow.setText(name1);
//                sexShow.setText(sex1);
//                idShow.setText(id1);
//                emailShow.setText(email1);
//                telShow.setText(tel1);
//                etNameShow.setText(etName1); //展示好
//
//            } catch (JSONException e) {
//                throw new RuntimeException(e);
//            }
//
//        }, error -> {
//
//        });

        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
        changeInfo.setOnClickListener(v -> changInfoMethod());
        saveInfo.setOnClickListener(v -> saveInfoMethod());
        deleteInfo.setOnClickListener(v -> deleteInfoMethod());
    }



    public void changInfoMethod() {
        //用本地的 account记录值去 调用函数
        isUpBySelf(currentAccount);
    }

    public void saveInfoMethod() {
        if (!isChange) return;

        //String Url = "http://118.178.138.167:3000/change/updateSubmit";
        String Url = new ConnectionUrl().getUrl()+"/change/updateSubmitUser";

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("u_oldAccount", oldAccount);
            jsonObject.put("u_account", accountShow.getText().toString().trim());
            jsonObject.put("u_num", numShow.getText().toString().trim());
            jsonObject.put("u_password", passwordShow.getText().toString().trim());
            jsonObject.put("u_name", nameShow.getText().toString().trim());
            jsonObject.put("u_sex", sexShow.getText().toString().trim());
            jsonObject.put("u_id", idShow.getText().toString().trim());
            jsonObject.put("u_email", emailShow.getText().toString().trim());
            jsonObject.put("u_tel", telShow.getText().toString().trim());
            jsonObject.put("u_et_name", etNameShow.getText().toString().trim());
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, Url, jsonObject, response -> {

            Toast.makeText(this, "修改成功！", Toast.LENGTH_SHORT).show();
            // 可修改部分
            accountShow.setFocusable(false);
            numShow.setFocusable(false);
            passwordShow.setFocusable(false);
            nameShow.setFocusable(false);
            sexShow.setFocusable(false);
            idShow.setFocusable(false);
            emailShow.setFocusable(false);
            telShow.setFocusable(false);
            etNameShow.setFocusable(false);
            isChange = false;

        }, error -> {
            String errorMessage = "修改失败：";
            if (error.networkResponse != null) {
                try {
                    // 尝试从错误响应体中解析JSON
                    String responseBody = new String(error.networkResponse.data, StandardCharsets.UTF_8);
                    JSONObject errorObject = new JSONObject(responseBody);
                    // 获取服务器返回的错误消息
                    errorMessage += errorObject.getString("message");
                } catch (JSONException e) {
                    // 如果解析JSON失败或字符编码问题
                    errorMessage += "无法解析错误消息";
                }
            } else {
                // 如果没有网络响应体，使用VolleyError的消息
                errorMessage += error.getMessage();
            }

            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
            Log.e("RegisterActivity", errorMessage);
        });

        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
    }

    public void deleteInfoMethod() {

        if (isChange) return;

        SharedPreferences sharedPreferences = getSharedPreferences("MyApplicationJava", MODE_PRIVATE);
        String token = sharedPreferences.getString("token", "");

        //String Url = "http://118.178.138.167:3000/change/deleteImage";
        String Url = new ConnectionUrl().getUrl()+"/change/deleteUser";

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("u_account", accountShow.getText().toString().trim());
            jsonObject.put("currentAccount", currentAccount);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, Url, jsonObject, response -> {
            Toast.makeText(this, "删除成功！", Toast.LENGTH_SHORT).show();
            finish();
        }, error -> {

            String errorMessage = "修改失败：";
            if (error.networkResponse != null) {
                try {
                    // 尝试从错误响应体中解析JSON
                    String responseBody = new String(error.networkResponse.data, StandardCharsets.UTF_8);
                    JSONObject errorObject = new JSONObject(responseBody);
                    // 获取服务器返回的错误消息
                    errorMessage += errorObject.getString("message");
                } catch (JSONException e) {
                    // 如果解析JSON失败或字符编码问题
                    errorMessage += "无法解析错误消息";
                }
            } else {
                // 如果没有网络响应体，使用VolleyError的消息
                errorMessage += error.getMessage();
            }

            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
            Log.e("RegisterActivity", errorMessage);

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

    public void isUpBySelf(String account){
        Toast.makeText(this, "请修改！ 管理员:"+account, Toast.LENGTH_SHORT).show();
        isChange = true;
        accountShow.setFocusableInTouchMode(true);
        numShow.setFocusableInTouchMode(true);
        passwordShow.setFocusableInTouchMode(true);
        nameShow.setFocusableInTouchMode(true);
        sexShow.setFocusableInTouchMode(true);
        idShow.setFocusableInTouchMode(true);
        emailShow.setFocusableInTouchMode(true);
        telShow.setFocusableInTouchMode(true);
        etNameShow.setFocusableInTouchMode(true);
    }


//    public void isUpBySelf(String account) {
//
//        SharedPreferences sharedPreferences = getSharedPreferences("MyApplicationJava", MODE_PRIVATE);
//        String token = sharedPreferences.getString("token", "");
//
//        //String Url = "http://118.178.138.167:3000/change/updateImageInfo?uploadNum=" + uploadNum;
//        String Url = new ConnectionUrl().getUrl()+"/change/updateUserInfo?currentAccount=" + account;
//
//        StringRequest stringRequest = new StringRequest(Request.Method.GET, Url, response -> {
//
//            try {
//                JSONArray jsonArray = new JSONArray(response);
//                if (jsonArray.length() == 0) {
//                    Toast.makeText(this, "无法修改非自己上传的信息", Toast.LENGTH_SHORT).show();
//                }
//                else {
//                    Toast.makeText(this, "请修改！", Toast.LENGTH_SHORT).show();
//                    isChange = true;
//                    accountShow.setFocusableInTouchMode(true);
//                    numShow.setFocusableInTouchMode(true);
//                    passwordShow.setFocusableInTouchMode(true);
//                    nameShow.setFocusableInTouchMode(true);
//                    sexShow.setFocusableInTouchMode(true);
//                    idShow.setFocusableInTouchMode(true);
//                    emailShow.setFocusableInTouchMode(true);
//                    telShow.setFocusableInTouchMode(true);
//                    etNameShow.setFocusableInTouchMode(true);
//
//                }
//            } catch (JSONException e) {
//                throw new RuntimeException(e);
//            }
//
//        }, error -> {
//
//        }) {
//            @Override
//            public Map<String, String> getHeaders() {
//                Map<String, String> headers = new HashMap<>();
//                headers.put("Authorization", "Bearer " + token);
//                return headers;
//            }
//        };
//
//        MyApplication.getInstance().getRequestQueue().add(stringRequest);
//
//    }
}