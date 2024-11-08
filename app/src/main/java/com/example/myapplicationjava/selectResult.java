package com.example.myapplicationjava;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.example.myapplicationjava.tools.JsonResponseHandler;
import com.example.myapplicationjava.tools.MyAdapter;
import com.example.myapplicationjava.tools.MyApplication;
import com.example.myapplicationjava.tools.ImageInfo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class selectResult extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MyAdapter myAdapter;
    List<ImageInfo> imageInfoList = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.select_result);

        Bundle extras = getIntent().getExtras();

        String imageSid = "",imageType = "";
        double imageStart = -1.0,imageEnd = -1.0,imageDepth = -1.0;

        if (extras != null) {
            imageSid = extras.getString("imageSid", "");
            imageStart = extras.getDouble("imageStart", -1.0);
            imageEnd = extras.getDouble("imageEnd", -1.0);
            imageDepth = extras.getDouble("imageDepth", -1.0);
            imageType = extras.getString("imageType", "");

        }   //从intent中获取数据

        //recycle控件
        recyclerView = findViewById(R.id.selectResultItems);

        //String Url = "http://118.178.138.167:3000/get/getImageInfo";   //接下来构建Url
        String Url = new ConnectionUrl().getUrl()+"/get/getImageInfo";

        if (!(imageSid.isEmpty() && imageType.isEmpty() && imageDepth < 0 && imageEnd < 0 && imageStart < 0)) {

            try {

                boolean isStart = true;
                if (!imageSid.isEmpty()) {
                    Url += ("?imageSid=" + URLEncoder.encode(imageSid, "UTF-8"));
                    isStart = false;
                }
                if (!imageType.isEmpty()) {
                    if (isStart) {
                        Url += ("?imageType=" + URLEncoder.encode(imageType, "UTF-8"));
                        isStart = false;
                    } else {
                        Url += ("&imageType=" + URLEncoder.encode(imageType, "UTF-8"));
                    }
                }
                if (imageDepth > 0) {
                    if (isStart) {
                        Url += ("?imageDepth=" + URLEncoder.encode(String.valueOf(imageDepth), "UTF-8"));
                        isStart = false;
                    } else {
                        Url += ("&imageDepth=" + URLEncoder.encode(String.valueOf(imageDepth), "UTF-8"));
                    }
                }
                if (imageStart > 0) {
                    if (isStart) {
                        Url += ("?imageStart=" + URLEncoder.encode(String.valueOf(imageStart), "UTF-8"));
                        isStart = false;
                    } else {
                        Url += ("&imageStart=" + URLEncoder.encode(String.valueOf(imageStart), "UTF-8"));
                    }
                }
                if (imageEnd > 0) {
                    if (isStart) {
                        Url += ("?imageEnd=" + URLEncoder.encode(String.valueOf(imageEnd), "UTF-8"));
                    } else {
                        Url += ("&imageEnd=" + URLEncoder.encode(String.valueOf(imageEnd), "UTF-8"));
                    }
                }

            } catch (UnsupportedEncodingException e) {
                throw new RuntimeException(e);
            }

        }

        Log.e("selectResult", Url);


        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, Url,null, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {
                try {
                    JSONArray jsonArray = apiResponse.getData().getJSONArray("result");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                        String pictureName = jsonObject1.getString("image_name");
                        String sName = jsonObject1.getString("stratum_name");
                        int start = (int) Double.parseDouble(jsonObject1.getString("ima_start"));
                        int end = (int) Double.parseDouble(jsonObject1.getString("ima_end"));
                        imageInfoList.add(new ImageInfo(pictureName, sName, start, end));
                    }
                    myAdapter = new MyAdapter(imageInfoList);
                    recyclerView.setAdapter(myAdapter);
                    recyclerView.setLayoutManager(new LinearLayoutManager(this));
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            else {
                Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
                Toast.makeText(this, apiResponse.getErrorMessage(), Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            Log.e("HTTP Error", error.toString());
            Toast.makeText(this, error.toString(), Toast.LENGTH_SHORT).show();
        });

//        StringRequest stringRequest = new StringRequest(Request.Method.GET, Url, response -> {
//
//            // 处理登录成功的响应
//            try {
//
//                JSONArray jsonArray = new JSONArray(response);
//                for (int i = 0; i < jsonArray.length(); i++) {
//                    JSONObject jsonObject1 = jsonArray.getJSONObject(i);
//                    String pictureName = jsonObject1.getString("image_name");
//                    String sName = jsonObject1.getString("stratum_name");
//                    int start = (int) Double.parseDouble(jsonObject1.getString("ima_start"));
//                    int end = (int) Double.parseDouble(jsonObject1.getString("ima_end"));
//                    imageInfoList.add(new ImageInfo(pictureName, sName, start, end));
//                }   //构建搜索结果的info集合
//                myAdapter = new MyAdapter(imageInfoList);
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
//            Log.e("selectResult", errorMessage);
//
//        });

        // 将请求添加到请求队列
        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);

    }

}