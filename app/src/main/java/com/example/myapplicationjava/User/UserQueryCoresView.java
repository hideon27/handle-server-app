package com.example.myapplicationjava.User;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.example.myapplicationjava.R;
import com.example.myapplicationjava.Tools.Function.CheckIntegrityUtil;
import com.example.myapplicationjava.Tools.Function.ConnectionUrl;
import com.example.myapplicationjava.Tools.Function.CoreTypeMapper;
import com.example.myapplicationjava.Tools.Function.JsonResponseHandler;
import com.example.myapplicationjava.Tools.MyApplication;
import com.example.myapplicationjava.Tools.Function.SharedPreferencesUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.text.SimpleDateFormat;

public class UserQueryCoresView extends AppCompatActivity {

    private EditText photoNameShow, sidShow, startShow, endShow, depthShow, typeShow, timeShow, uploaderShow;
    private ImageView imageView;
    String imageId;
    private String segTypeCode = "";
    private boolean isChange = false;
    private Button changeInfo, saveInfo, deleteInfo;

    private SharedPreferencesUtils sharedPreferencesUtils;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.user_querycores_view);
        sharedPreferencesUtils = new SharedPreferencesUtils(this);

        String pictureName = Objects.requireNonNull(getIntent().getExtras()).getString("pictureName");  //获取图片名称
        imageId = Objects.requireNonNull(getIntent().getExtras()).getString("imageId");
        imageView = findViewById(R.id.picture_show);

        photoNameShow = findViewById(R.id.photoNameShow);
        sidShow = findViewById(R.id.sidShow);
        startShow = findViewById(R.id.startShow);
        endShow = findViewById(R.id.endShow);
        depthShow = findViewById(R.id.depthShow);
        typeShow = findViewById(R.id.typeShow);
        timeShow = findViewById(R.id.timeShow);
        uploaderShow = findViewById(R.id.uploaderShow);


        changeInfo = findViewById(R.id.changeInfo);
        saveInfo = findViewById(R.id.saveInfo);
        deleteInfo = findViewById(R.id.deleteInfo);


        String Url = new ConnectionUrl().getUrl()+"/change/showImageInfo?imageId="+imageId+"&pictureName="+pictureName;
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, Url,null, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            String name, path, time, uploader, sid, start, end, depth, type;
            if (apiResponse.isSuccess()) {
                try {
                    JSONObject jsonObject = apiResponse.getData().getJSONArray("result").getJSONObject(0);
                    name = jsonObject.getString("imageName");
                    path = jsonObject.getString("imagePath");
                    time = jsonObject.getString("uploadTime");
                    uploader = jsonObject.getString("uploaderNum");
                    sid = jsonObject.getString("stratumId");
                    start = jsonObject.getString("segStart");
                    end = jsonObject.getString("segEnd");
                    depth = jsonObject.getString("segLen");
                    type = jsonObject.getString("segType");
                    segTypeCode = type;
                    showImage(imageId);
                    photoNameShow.setText(name);
                    sidShow.setText(sid);
                    startShow.setText(start);
                    endShow.setText(end);
                    depthShow.setText(depth);
                    typeShow.setText(CoreTypeMapper.toDisplayName(type));
                    try {
                        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
                        Date date = inputFormat.parse(time);
                        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        String formattedDateTime = outputFormat.format(date);
                        timeShow.setText(formattedDateTime);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
//                    timeShow.setText(time);
                    uploaderShow.setText(uploader); //展示好
                }catch (JSONException e) {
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

        changeInfo.setOnClickListener(v -> changInfoMethod());
        saveInfo.setOnClickListener(v -> saveInfoMethod());
        deleteInfo.setOnClickListener(v -> deleteInfoMethod());

    }

    public void showImage(String imageId) {
        String imageUrl = new ConnectionUrl().getUrl()+"/images/" + imageId + ".jpg";
        StringRequest stringRequest = new StringRequest(Request.Method.GET, imageUrl, response -> {
            byte[] decodedString = Base64.decode(response, Base64.DEFAULT);
            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
            imageView.setImageBitmap(decodedByte);
        }, error -> {

        });

        MyApplication.getInstance().getRequestQueue().add(stringRequest);
    }


    public void changInfoMethod() {
        isUpBySelf(uploaderShow.getText().toString().trim());
    }

    public void saveInfoMethod() {
        if (!isChange) return;

        //String Url = "http://118.178.138.167:3000/change/updateSubmit";
        String Url = new ConnectionUrl().getUrl()+"/change/updateSubmit";

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("imageId", imageId);
            jsonObject.put("imageName", photoNameShow.getText().toString().trim());
            jsonObject.put("stratumId", sidShow.getText().toString().trim());
            jsonObject.put("segStart", startShow.getText().toString().trim());
            jsonObject.put("segEnd", endShow.getText().toString().trim());
            jsonObject.put("segLen", depthShow.getText().toString().trim());
            segTypeCode = typeShow.getText().toString().trim();
            jsonObject.put("segType", segTypeCode);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, Url, jsonObject, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {
                Toast.makeText(this, "修改成功！", Toast.LENGTH_SHORT).show();
                photoNameShow.setFocusable(false);
                sidShow.setFocusable(false);
                startShow.setFocusable(false);
                endShow.setFocusable(false);
                depthShow.setFocusable(false);
                typeShow.setFocusable(false);
                typeShow.setText(CoreTypeMapper.toDisplayName(segTypeCode));
                isChange = false;

                CheckIntegrityUtil checkIntegrityUtil = new CheckIntegrityUtil(this,sidShow.getText().toString().trim(),"",
                        photoNameShow.getText().toString().trim()+"已修改;岩柱" +sidShow.getText().toString().trim()+"完整性:","修改岩芯图片");
                checkIntegrityUtil.checkStratumIntegrity(() -> {});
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

        String Url = new ConnectionUrl().getUrl()+"/change/deleteImage";

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("imageId", imageId);
            jsonObject.put("uploadNum", uploaderShow.getText().toString().trim());
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, Url, jsonObject, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {
                Toast.makeText(this, "删除成功！", Toast.LENGTH_SHORT).show();

                CheckIntegrityUtil checkIntegrityUtil = new CheckIntegrityUtil(this,sidShow.getText().toString().trim(),"",
                        photoNameShow.getText().toString().trim()+"已删除;岩柱" +sidShow.getText().toString().trim()+"完整性:","删除岩芯图片");
                checkIntegrityUtil.checkStratumIntegrity(() -> {});

                finish();
            }
            else {
                Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
                Toast.makeText(this, apiResponse.getErrorMessage(), Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            Log.e("HTTP Error", error.toString());
            Toast.makeText(this, error.toString(), Toast.LENGTH_SHORT).show();
        }){
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };
        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
    }

    public void isUpBySelf(String uploadNum) {

        String token = sharedPreferencesUtils.getString("token", "");

        String Url = new ConnectionUrl().getUrl()+"/change/updateImageInfo?uploadNum=" + uploadNum;


        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, Url,null, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {
                Toast.makeText(this, "请修改！", Toast.LENGTH_SHORT).show();
//                nameOld = photoNameShow.getText().toString().trim();
                isChange = true;
                photoNameShow.setFocusableInTouchMode(true);
                sidShow.setFocusableInTouchMode(true);
                startShow.setFocusableInTouchMode(true);
                endShow.setFocusableInTouchMode(true);
                depthShow.setFocusableInTouchMode(true);
                typeShow.setFocusableInTouchMode(true);
                typeShow.setText(segTypeCode);
            }
            else {
                Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
                Toast.makeText(this, "无法修改非自己上传的信息", Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            Log.e("HTTP Error", error.toString());
            Toast.makeText(this, error.toString(), Toast.LENGTH_SHORT).show();
        }){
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
