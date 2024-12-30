package com.example.myapplicationjava.Admin;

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
import com.example.myapplicationjava.R;
import com.example.myapplicationjava.Tools.ConnectionUrl;
import com.example.myapplicationjava.Tools.JsonResponseHandler;
import com.example.myapplicationjava.Tools.AdminMyAdapterQueryUser;
import com.example.myapplicationjava.Tools.MyApplication;
import com.example.myapplicationjava.Tools.UserInfo;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class AdminQueryUsersResults extends AppCompatActivity {
    private RecyclerView recyclerView;
    private AdminMyAdapterQueryUser myAdapter;
    List<UserInfo> userInfoList = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.admin_queryusers_results);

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
        recyclerView = findViewById(R.id.RecyclerViewAdminQueryUsers);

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
                                    String account_1 = jsonObject1.getString("uAccount");
                                    String num_1 = jsonObject1.getString("uNum");
                                    String name_1 = jsonObject1.getString("uName");
                                    String sex_1 = jsonObject1.getString("uSex");
                                    String tel_1 = jsonObject1.getString("uTel");
                                    userInfoList.add(new UserInfo(account_1, num_1, name_1, sex_1,tel_1));
                                }   //构建搜索结果的info集合
                                myAdapter = new AdminMyAdapterQueryUser(userInfoList);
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
