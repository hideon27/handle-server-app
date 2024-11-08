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

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.JsonRequest;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.example.myapplicationjava.tools.JsonResponseHandler;
import com.example.myapplicationjava.tools.MyApplication;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class selectResultView extends AppCompatActivity {

    private EditText photoNameShow, sidShow, startShow, endShow, depthShow, typeShow, timeShow, uploaderShow;
    private ImageView imageView;
    String nameOld;
    private boolean isChange = false;
    private Button changeInfo, saveInfo, deleteInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.select_result_view);

        String pictureName = Objects.requireNonNull(getIntent().getExtras()).getString("pictureName");  //获取图片名称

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


        //String Url = "http://118.178.138.167:3000/change/showImageInfo?imageName=" + pictureName;
        String Url = new ConnectionUrl().getUrl()+"/change/showImageInfo?imageName=" + pictureName;


        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, Url,null, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            String name, path, time, uploader, sid, start, end, depth, type;
            if (apiResponse.isSuccess()) {
                try {
                    JSONObject jsonObject = apiResponse.getData().getJSONArray("result").getJSONObject(0);
                    name = jsonObject.getString("image_name");
                    path = jsonObject.getString("image_path");
                    time = jsonObject.getString("upload_time");
                    uploader = jsonObject.getString("uploader_num");
                    sid = jsonObject.getString("image_sid");
                    start = jsonObject.getString("ima_start");
                    end = jsonObject.getString("ima_end");
                    depth = jsonObject.getString("ima_depth");
                    type = jsonObject.getString("s_type");
                    showImage(name);
                    photoNameShow.setText(name);
                    sidShow.setText(sid);
                    startShow.setText(start);
                    endShow.setText(end);
                    depthShow.setText(depth);
                    typeShow.setText(type);
                    timeShow.setText(time);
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

//        StringRequest stringRequest = new StringRequest(Request.Method.GET, Url, response -> {
//            JSONArray jsonArray;
//            JSONObject jsonObject;
//            String name, path, time, uploader, sid, start, end, depth, type;
//            try {
//                jsonArray = new JSONArray(response);
//                jsonObject = jsonArray.getJSONObject(0);
//                name = jsonObject.getString("image_name");
//                path = jsonObject.getString("image_path");
//                time = jsonObject.getString("upload_time");
//                uploader = jsonObject.getString("uploader_num");
//                sid = jsonObject.getString("image_sid");
//                start = jsonObject.getString("ima_start");
//                end = jsonObject.getString("ima_end");
//                depth = jsonObject.getString("ima_depth");
//                type = jsonObject.getString("s_type");
//
//                showImage(name);
//
//                photoNameShow.setText(name);
//                sidShow.setText(sid);
//                startShow.setText(start);
//                endShow.setText(end);
//                depthShow.setText(depth);
//                typeShow.setText(type);
//                timeShow.setText(time);
//                uploaderShow.setText(uploader); //展示好
//            } catch (JSONException e) {
//                throw new RuntimeException(e);
//            }
//        }, error -> {
//        });

        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);

        changeInfo.setOnClickListener(v -> changInfoMethod());
        saveInfo.setOnClickListener(v -> saveInfoMethod());
        deleteInfo.setOnClickListener(v -> deleteInfoMethod());

    }

    public void showImage(String name) {
        //String imageUrl = "http://118.178.138.167:3000/images/" + name + ".jpg";
        String imageUrl = new ConnectionUrl().getUrl()+"/images/" + name + ".jpg";
        //Glide.with(this).load(imageUrl).into(imageView); node.js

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
            jsonObject.put("imageName", photoNameShow.getText().toString().trim());
            jsonObject.put("imageSid", sidShow.getText().toString().trim());
            jsonObject.put("imageStart", startShow.getText().toString().trim());
            jsonObject.put("imageEnd", endShow.getText().toString().trim());
            jsonObject.put("imageDepth", depthShow.getText().toString().trim());
            jsonObject.put("imageType", typeShow.getText().toString().trim());
            jsonObject.put("imageNameOld", nameOld);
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
                nameOld = null;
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

        SharedPreferences sharedPreferences = getSharedPreferences("MyApplicationJava", MODE_PRIVATE);
        String token = sharedPreferences.getString("token", "");

        //String Url = "http://118.178.138.167:3000/change/deleteImage";
        String Url = new ConnectionUrl().getUrl()+"/change/deleteImage";

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("imageName", photoNameShow.getText().toString().trim());
            jsonObject.put("uploadNum", uploaderShow.getText().toString().trim());
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, Url, jsonObject, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {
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

        SharedPreferences sharedPreferences = getSharedPreferences("MyApplicationJava", MODE_PRIVATE);
        String token = sharedPreferences.getString("token", "");

        //String Url = "http://118.178.138.167:3000/change/updateImageInfo?uploadNum=" + uploadNum;
        String Url = new ConnectionUrl().getUrl()+"/change/updateImageInfo?uploadNum=" + uploadNum;


        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, Url,null, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {
                Toast.makeText(this, "请修改！", Toast.LENGTH_SHORT).show();
                nameOld = photoNameShow.getText().toString().trim();
                isChange = true;
                photoNameShow.setFocusableInTouchMode(true);
                sidShow.setFocusableInTouchMode(true);
                startShow.setFocusableInTouchMode(true);
                endShow.setFocusableInTouchMode(true);
                depthShow.setFocusableInTouchMode(true);
                typeShow.setFocusableInTouchMode(true);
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

//        StringRequest stringRequest = new StringRequest(Request.Method.GET, Url, response -> {
//            try {
//                JSONArray jsonArray = new JSONArray(response);
//                if (jsonArray.length() == 0) {
//                    Toast.makeText(this, "无法修改非自己上传的信息", Toast.LENGTH_SHORT).show();
//                }
//                else {
//                    Toast.makeText(this, "请修改！", Toast.LENGTH_SHORT).show();
//                    nameOld = photoNameShow.getText().toString().trim();
//                    isChange = true;
//                    photoNameShow.setFocusableInTouchMode(true);
//                    sidShow.setFocusableInTouchMode(true);
//                    startShow.setFocusableInTouchMode(true);
//                    endShow.setFocusableInTouchMode(true);
//                    depthShow.setFocusableInTouchMode(true);
//                    typeShow.setFocusableInTouchMode(true);
//
//                }
//            } catch (JSONException e) {
//                throw new RuntimeException(e);
//            }
//        }, error -> {
//        }) {
//            @Override
//            public Map<String, String> getHeaders() {
//                Map<String, String> headers = new HashMap<>();
//                headers.put("Authorization", "Bearer " + token);
//                return headers;
//            }
//        };

        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);

    }
}