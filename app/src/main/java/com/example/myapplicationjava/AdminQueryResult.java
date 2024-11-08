package com.example.myapplicationjava;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.example.myapplicationjava.tools.JsonResponseHandler;
import com.example.myapplicationjava.tools.MyAdapterUser;
import com.example.myapplicationjava.tools.MyApplication;
import com.example.myapplicationjava.tools.UserInfo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class AdminQueryResult extends AppCompatActivity {
    private RecyclerView recyclerView;
    private MyAdapterUser myAdapter;
    List<UserInfo> userInfoList = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.admin_queryresults);

        Bundle extras = getIntent().getExtras();

        String account = "",num = "",name = "",sex = "",tel = "";

        if (extras != null) {
            account = extras.getString("u_account", "");
            num = extras.getString("u_num", "");
            name = extras.getString("u_name", "");
            sex = extras.getString("u_sex", "");
            tel = extras.getString("u_tel", "");

        }   //从intent中获取数据

        //recycle控件
        recyclerView = findViewById(R.id.selectResultItemsUsers);

        //String Url = "http://118.178.138.167:3000/get/getImageInfo";   //接下来构建Url
        String Url = new ConnectionUrl().getUrl()+"/get/getUserInfo";

        if (!(account.isEmpty() && num.isEmpty() && name.isEmpty() && sex.isEmpty() && tel.isEmpty())) {

            try {

                boolean isStart = true;
                if (!account.isEmpty()) {
                    Url += ("?account=" + URLEncoder.encode(account, "UTF-8"));
                    isStart = false;
                }
                if (!num.isEmpty()) {
                    if (isStart) {
                        Url += ("?num=" + URLEncoder.encode(num, "UTF-8"));
                        isStart = false;
                    } else {
                        Url += ("&num=" + URLEncoder.encode(num, "UTF-8"));
                    }
                }
                if (!name.isEmpty()) {
                    if (isStart) {
                        Url += ("?name=" + URLEncoder.encode(String.valueOf(name), "UTF-8"));
                        isStart = false;
                    } else {
                        Url += ("&name=" + URLEncoder.encode(String.valueOf(name), "UTF-8"));
                    }
                }
                if (!sex.isEmpty()) {
                    if (isStart) {
                        Url += ("?sex=" + URLEncoder.encode(String.valueOf(sex), "UTF-8"));
                        isStart = false;
                    } else {
                        Url += ("&sex=" + URLEncoder.encode(String.valueOf(sex), "UTF-8"));
                    }
                }
                if (!tel.isEmpty()) {
                    if (isStart) {
                        Url += ("?tel=" + URLEncoder.encode(String.valueOf(tel), "UTF-8"));
                    } else {
                        Url += ("&tel=" + URLEncoder.encode(String.valueOf(tel), "UTF-8"));
                    }
                }

            } catch (UnsupportedEncodingException e) {
                throw new RuntimeException(e);
            }

        }

        //Log.e("adminQueryResults", Url);
        JsonObjectRequest jsonObjectRequest = getJsonObjectRequest(Url);
        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);

//        StringRequest stringRequest = new StringRequest(Request.Method.GET, Url, response -> {
//
//            // 处理登录成功的响应
//            try {
//                JSONArray jsonArray = new JSONArray(response);
//                for (int i = 0; i < jsonArray.length(); i++) {
//                    JSONObject jsonObject1 = jsonArray.getJSONObject(i);
//                    String acoount_1 = jsonObject1.getString("u_account");
//                    String num_1 = jsonObject1.getString("u_num");
//                    String name_1 = jsonObject1.getString("u_name");
//                    String sex_1 = jsonObject1.getString("u_sex");
//                    String tel_1 = jsonObject1.getString("u_tel");
//                    userInfoList.add(new UserInfo(acoount_1, num_1, name_1, sex_1,tel_1));
//                }   //构建搜索结果的info集合
//                myAdapter = new MyAdapterUser(userInfoList);
//                recyclerView.setAdapter(myAdapter);
//                recyclerView.setLayoutManager(new LinearLayoutManager(this));
//
//            } catch (JSONException e) {
//                throw new RuntimeException(e);
//            }
//
//        }, error -> {
//
//            String errorMessage = "获取失败：";
//            if (error.networkResponse != null) {
//                try {
//                    // 尝试从错误响应体中解析JSON
//                    String responseBody = new String(error.networkResponse.data, StandardCharsets.UTF_8);
//                    JSONObject errorObject = new JSONObject(responseBody);
//                    // 获取服务器返回的错误消息
//                    errorMessage += errorObject.getString("message");
//                } catch (JSONException e) {
//                    // 如果解析JSON失败或字符编码问题
//                    errorMessage += "无法解析错误消息";
//                }
//            } else {
//                // 如果没有网络响应体，使用VolleyError的消息
//                errorMessage += ": " + error.getMessage();
//            }
//
//            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
//            Log.e("adminQueryResults", errorMessage);
//
//        });
//
//        // 将请求添加到请求队列
//        MyApplication.getInstance().getRequestQueue().add(stringRequest);

    }
    @NonNull
    private JsonObjectRequest getJsonObjectRequest(String url) {
            return new JsonObjectRequest(Request.Method.GET, url, null,
                    response -> {
                        JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
                        if (apiResponse.isSuccess()) {
                            try {
                                for (int i = 0; i < apiResponse.getData().getJSONArray("result").length(); i++) {
                                    JSONObject jsonObject1 = apiResponse.getData().getJSONArray("result").getJSONObject(i);
                                    String account_1 = jsonObject1.getString("u_account");
                                    String num_1 = jsonObject1.getString("u_num");
                                    String name_1 = jsonObject1.getString("u_name");
                                    String sex_1 = jsonObject1.getString("u_sex");
                                    String tel_1 = jsonObject1.getString("u_tel");
                                    userInfoList.add(new UserInfo(account_1, num_1, name_1, sex_1,tel_1));
                                }   //构建搜索结果的info集合
                                myAdapter = new MyAdapterUser(userInfoList);
                                recyclerView.setAdapter(myAdapter);
                                recyclerView.setLayoutManager(new LinearLayoutManager(this));
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        } else {
                            Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
                            Toast.makeText(this, apiResponse.getErrorMessage(), Toast.LENGTH_SHORT).show();
                        }

                    },
                    error -> {
                Log.e("HTTP Error", error.toString());
                Toast.makeText(this, error.toString(), Toast.LENGTH_SHORT).show();
            });}


}
