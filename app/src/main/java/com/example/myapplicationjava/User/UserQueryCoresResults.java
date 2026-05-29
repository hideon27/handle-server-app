package com.example.myapplicationjava.User;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.myapplicationjava.R;
import com.example.myapplicationjava.Tools.Function.ConnectionUrl;
import com.example.myapplicationjava.Tools.Function.JsonResponseHandler;
import com.example.myapplicationjava.Tools.UserMyAdapterQueryCore;
import com.example.myapplicationjava.Tools.MyApplication;
import com.example.myapplicationjava.Tools.ImageInfo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class UserQueryCoresResults extends AppCompatActivity {

    private RecyclerView recyclerView;
    private UserMyAdapterQueryCore userMyAdapterQueryCore;
    List<ImageInfo> imageInfoList = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.user_querycores_results);

        Bundle extras = getIntent().getExtras();

        String imageName = "",segType = "",stratumId = "",uploaderNum = "",imageId = "";
        double segStart = -1.0,segEnd = -1.0,segLen = -1.0;

        if (extras != null) {
            imageId = extras.getString("imageId", "");
            imageName = extras.getString("imageName", "");
            segStart = extras.getDouble("segStart", -1.0);
            segEnd = extras.getDouble("segEnd", -1.0);
            segLen = extras.getDouble("segLen", -1.0);
            segType = extras.getString("segType", "");
            stratumId = extras.getString("stratumId", "");
            uploaderNum = extras.getString("uploaderNum", "");


        }   //从intent中获取数据

        //recycle控件
        recyclerView = findViewById(R.id.RecyclerViewUserQueryCores);
        String Url = new ConnectionUrl().getUrl()+"/change/showImageInfo";

        if (!(imageId.isEmpty() && imageName.isEmpty() && segType.isEmpty() && segLen < 0 && segEnd < 0 && segStart < 0 && stratumId.isEmpty() && uploaderNum.isEmpty())) {

            try {

                boolean isStart = true;
                if(!imageName.isEmpty()){
                    Url += ("?imageName=" + URLEncoder.encode(imageName, "UTF-8"));
                    isStart = false;
                }
                if (!imageId.isEmpty()) {
                    if (isStart) {
                        Url += ("?imageId=" + URLEncoder.encode(imageId, "UTF-8"));
                        isStart = false;
                    } else {
                        Url += ("&imageId=" + URLEncoder.encode(imageId, "UTF-8"));
                    }
                }
                if (!segType.isEmpty()) {
                    if (isStart) {
                        Url += ("?segType=" + URLEncoder.encode(segType, "UTF-8"));
                        isStart = false;
                    } else {
                        Url += ("&segType=" + URLEncoder.encode(segType, "UTF-8"));
                    }
                }

                if (segLen > 0) {
                    if (isStart) {
                        Url += ("?segLen=" + segLen);
                        isStart = false;
                    } else {
                        Url += ("&segLen=" + segLen);
                    }
                }

                if (segStart > 0) {
                    if (isStart) {
                        Url += ("?segStart=" + segStart);
                        isStart = false;
                    } else {
                        Url += ("&segStart=" + segStart);
                    }
                }

                if (segEnd > 0) {
                    if (isStart) {
                        Url += ("?segEnd=" + segEnd);
                        isStart = false;
                    } else {
                        Url += ("&segEnd=" + segEnd);
                    }
                }

                if (!stratumId.isEmpty()) {
                    if (isStart) {
                        Url += ("?stratumId=" + URLEncoder.encode(stratumId, "UTF-8"));
                        isStart = false;
                    } else {
                        Url += ("&stratumId=" + URLEncoder.encode(stratumId, "UTF-8"));
                    }
                }
                if (!uploaderNum.isEmpty()) {
                    if (isStart) {
                        Url += ("?uploaderNum=" + URLEncoder.encode(uploaderNum, "UTF-8"));
                        isStart = false;
                    } else {
                        Url += ("&uploaderNum=" + URLEncoder.encode(uploaderNum, "UTF-8"));
                    }
                }
            } catch (UnsupportedEncodingException e) {
                throw new RuntimeException(e);
            }

        }
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, Url,null, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {
                try {
                    JSONArray jsonArray = apiResponse.getData().getJSONArray("result");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                        String pictureId = jsonObject1.getString("imageId");
                        String pictureName = jsonObject1.getString("imageName");
                        String sName = jsonObject1.getString("stratumName");
                        double start = Double.parseDouble(jsonObject1.getString("segStart"));
                        double end = Double.parseDouble(jsonObject1.getString("segEnd"));
                        imageInfoList.add(new ImageInfo(pictureId,pictureName, sName, start, end));
                    }
                    userMyAdapterQueryCore = new UserMyAdapterQueryCore(imageInfoList);
                    recyclerView.setAdapter(userMyAdapterQueryCore);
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
        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);

    }

}
