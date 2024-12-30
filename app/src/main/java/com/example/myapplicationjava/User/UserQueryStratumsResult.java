package com.example.myapplicationjava.User;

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
import com.example.myapplicationjava.Tools.StratumInfo;
import com.example.myapplicationjava.Tools.UserMyAdapterQueryStratum;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class UserQueryStratumsResult extends AppCompatActivity {
    private RecyclerView recyclerView;
    private UserMyAdapterQueryStratum myAdapter;
    List<StratumInfo> stratumInfoList = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.user_querystratums_results);

        Bundle extras = getIntent().getExtras();

        String stratumId="", stratumName="", stratumLen="", stratumAdd="", stratumPro="", stratumIntegrity="";

        if (extras != null) {

            stratumId = extras.getString("stratumId", "");
            stratumName = extras.getString("stratumName", "");
            stratumLen = extras.getString("stratumLen", "");
            stratumAdd = extras.getString("stratumAdd", "");
            stratumPro = extras.getString("stratumPro", "");
            stratumIntegrity = extras.getString("stratumIntegrity", "");


        }   //从intent中获取数据

        //recycle控件
        recyclerView = findViewById(R.id.RecyclerViewUserQueryStratums);

        //String Url = "http://118.178.138.167:3000/get/getImageInfo";   //接下来构建Url
        String Url = new ConnectionUrl().getUrl()+"/get/getStratumInfo";

        if (!(stratumId.isEmpty() && stratumName.isEmpty() && stratumLen.isEmpty() && stratumAdd.isEmpty() && stratumPro.isEmpty() && stratumIntegrity.isEmpty())) {

            try {
                boolean isStart = true;
                if (!stratumId.isEmpty()) {
                    Url += ("?stratumId=" + URLEncoder.encode(stratumId, "UTF-8"));
                    isStart = false;
                }
                if (!stratumName.isEmpty()) {
                    if (isStart) {
                        Url += ("?stratumName=" + URLEncoder.encode(stratumName, "UTF-8"));
                        isStart = false;
                    } else {
                        Url += ("&stratumName=" + URLEncoder.encode(stratumName, "UTF-8"));
                    }
                }
                if (!stratumLen.isEmpty()) {
                    if (isStart) {
                        Url += ("?stratumLen=" + URLEncoder.encode(stratumLen, "UTF-8"));
                        isStart = false;
                    } else {
                        Url += ("&stratumLen=" + URLEncoder.encode(stratumLen, "UTF-8"));
                    }
                }
                if (!stratumAdd.isEmpty()) {
                    if (isStart) {
                        Url += ("?stratumAdd=" + URLEncoder.encode(stratumAdd, "UTF-8"));
                        isStart = false;
                    } else {
                        Url += ("&stratumAdd=" + URLEncoder.encode(stratumAdd, "UTF-8"));
                    }
                }
                if (!stratumPro.isEmpty()) {
                    if (isStart) {
                        Url += ("?stratumPro=" + URLEncoder.encode(stratumPro, "UTF-8"));
                        isStart = false;
                    } else {
                        Url += ("&stratumPro=" + URLEncoder.encode(stratumPro, "UTF-8"));
                    }
                }
                if (!stratumIntegrity.isEmpty()) {
                    if (isStart) {
                        Url += ("?stratumIntegrity=" + URLEncoder.encode(stratumIntegrity, "UTF-8"));
                        isStart = false;
                    } else {
                        Url += ("&stratumIntegrity=" + URLEncoder.encode(stratumIntegrity, "UTF-8"));
                    }
                }

            } catch (UnsupportedEncodingException e) {
                throw new RuntimeException(e);
            }

        }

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

                                    String stratumId_1 = jsonObject1.getString("stratumId");
                                    String stratumName_1 = jsonObject1.getString("stratumName");
                                    Double stratumLen_1 = jsonObject1.getDouble("stratumLen");
                                    String stratumAdd_1 = jsonObject1.getString("stratumAdd");
                                    String stratumPro_1 = jsonObject1.getString("stratumPro");
                                    String stratumIntegrity_1 = jsonObject1.getString("integrity");
                                    String createTime_1 = jsonObject1.getString("createTime");

                                    stratumInfoList.add(new StratumInfo(stratumId_1, stratumName_1, stratumLen_1, stratumAdd_1, stratumPro_1, stratumIntegrity_1, createTime_1));

                                }   //构建搜索结果的info集合
                                myAdapter = new UserMyAdapterQueryStratum(stratumInfoList);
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
