package com.example.myapplicationjava.main_ui;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.example.myapplicationjava.ConnectionUrl;
import com.example.myapplicationjava.R;
import com.example.myapplicationjava.tools.MyApplication;

import android.content.SharedPreferences;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;


public class Fragment_profile extends Fragment {


    private View root;
    private TextView tvName,tvAccount,tvEmail,tvTel,tvRegDate;
    public Fragment_profile() {

    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        if (root == null) {
            root = inflater.inflate(R.layout.fragment_profile, container, false);
        }
        // Inflate the layout for this fragment
        tvName = root.findViewById(R.id.tvName);
        tvAccount = root.findViewById(R.id.tvAccount);
        tvEmail = root.findViewById(R.id.tvEmail);
        tvTel = root.findViewById(R.id.tvTel);
        tvRegDate = root.findViewById(R.id.tvRegDate);

        profile();



        return root;
    }

    public void profile(){
        //获取token
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("MyApplicationJava", Activity.MODE_PRIVATE);
        String token = sharedPreferences.getString("token", "");

        //String Url = "http://118.178.138.167:3000/change/deleteImage";
        String Url = new ConnectionUrl().getUrl()+"/userinfo";


        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, Url,null, response -> {
            try {

                tvName.setText(response.getString("u_name"));
                tvAccount.setText(response.getString("u_account"));
                tvEmail.setText(response.getString("u_email"));
                tvTel.setText(response.getString("u_tel"));
                tvRegDate.setText(response.getString("u_regdate"));
                Log.e("11", (String) tvName.getText());
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {

            String errorMessage = "失败：";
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
}