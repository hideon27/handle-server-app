package com.example.myapplicationjava;


import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;


import com.android.volley.Request;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.example.myapplicationjava.VelloyTool.VolleyMultipartRequest;
import com.example.myapplicationjava.tools.JsonResponseHandler;
import com.example.myapplicationjava.tools.MyApplication;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;


public class TakePhoto extends AppCompatActivity {

    private final int CAMERA_PERMISSION_REQUEST_CODE = 101;

    private int checkedItem = 0; // 岩芯默认选中的item
    private Uri imageUri;
    private ImageView image;

    private String imageUploadPath ="C:/Users/hideon27/IdeaProjects/handle/src/main/resources/pictures/" ;

    //五个按钮的控件
    private Button uploadPhotoButton, takePhotoButton, detectPicture, upload, SID_choose;
    //所有edittext的控件
    private EditText photo_name, m_start, m_end, m_depth, m_type, SIDname;
    String SID;

    //拍照的launcher
    private ActivityResultLauncher<Uri> takePictureLauncher;

    private ActivityResultLauncher<Intent> uploadPictureLauncher;

    private ActivityResultLauncher<String[]> permission_request_launch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.take_photo);


        image = findViewById(R.id.tp_picture);
        image.setImageURI(getIntent().getData());

        uploadPhotoButton = findViewById(R.id.tp_reload_from_album);
        takePhotoButton = findViewById(R.id.tp_re_picture);
        detectPicture = findViewById(R.id.detect);
        upload = findViewById(R.id.submit_picture);
        SID_choose = findViewById(R.id.SID_Choose);
        //拿到按钮控件对象

        photo_name = findViewById(R.id.photo_name);
        m_start = findViewById(R.id.m_start);
        m_end = findViewById(R.id.m_end);
        m_depth = findViewById(R.id.m_depth);
        m_type = findViewById(R.id.m_type);
        SIDname = findViewById(R.id.SID);
        //edittext控件对象

        //detect核心功能，暂时直接返回
        detectPicture.setOnClickListener(v -> {
            // todo  将 调用检测api返回数据
            m_type.setText("表层");
        });

        SID_choose.setOnClickListener(v -> getStratumName()); //岩芯选择


        //注册回调
        takePictureLauncher = registerForActivityResult(new ActivityResultContracts.TakePicture(), result -> {
            if (result) {
                image.setImageURI(null);
                image.setImageURI(imageUri);
            }
        });


        uploadPictureLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result2 -> {
            if (result2.getResultCode() == Activity.RESULT_OK && result2.getData() != null) {
                // 图片选择成功，获取图片的Uri
                Uri selectedImageUri = result2.getData().getData();
                if (selectedImageUri != null) {
                    // 将图片Uri设置到ImageView中
                    image.setImageURI(null);
                    image.setImageURI(selectedImageUri);
                }
            }
        });

        permission_request_launch = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {
                    Boolean cameraPermissionGranted = result.get(Manifest.permission.CAMERA);
                    if (cameraPermissionGranted != null && cameraPermissionGranted) {
                        // 权限被授予，执行需要权限的操作
                        takePicture();
                    } else {
                        // 权限被拒绝，展示一个Toast或对话框告知用户
                        Toast.makeText(this, "无法打开摄像机", Toast.LENGTH_SHORT).show();
                    }
                });


        takePhotoButton.setOnClickListener(v -> checkPermission());
        uploadPhotoButton.setOnClickListener(v -> uploadPicture());

        upload.setOnClickListener(v -> uploadToInternet());

    }

    //启动相册
    private void uploadPicture() {
        // 创建打开图库的Intent
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        // 启动Intent
        uploadPictureLauncher.launch(intent);
    }


    //启动activityLaunch，拍照
    private void takePicture() {
        File imageFile = new File(getExternalFilesDir(null), "output_image.jpg");
        imageUri = FileProvider.getUriForFile(this, "com.example.myapplicationjava.fileprovider", imageFile);
        takePictureLauncher.launch(imageUri);
    }
    private void checkPermission() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            //如果没有权限，申请
            ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_REQUEST_CODE);
                //设置如果获得权限以后的操作
                permission_request_launch.launch(new String[] {Manifest.permission.CAMERA});

            } else {
                //如果有权限，打开摄像机
                takePicture();
            }
    }

    //选择岩芯代码
    private void getStratumName() {

        //String url = "http://118.178.138.167:3000/getStratumName";
        String url = new ConnectionUrl().getUrl()+"/getStratumName";
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null ,response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {
                try {
                    JSONArray jsonArray = apiResponse.getData().getJSONArray("result");
                    String[] StratumNames = new String[jsonArray.length()];
                    String[] StratumId = new String[jsonArray.length()];
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        StratumNames[i] = jsonObject.getString("stratum_name");
                        StratumId[i] = jsonObject.getString("stratum_id");
                    }
                    // 在数据准备好后显示对话框
                    showRadioButtonDialog(StratumNames, StratumId);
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

//        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
//                response -> {
//                    try {
//                        JSONArray jsonArray = new JSONArray(response);
//                        String[] StratumNames = new String[jsonArray.length()];
//                        String[] StratumId = new String[jsonArray.length()];
//                        for (int i = 0; i < jsonArray.length(); i++) {
//                            JSONObject jsonObject = jsonArray.getJSONObject(i);
//                            StratumNames[i] = jsonObject.getString("stratum_name");
//                            StratumId[i] = jsonObject.getString("stratum_id");
//                        }
//                        // 在数据准备好后显示对话框
//                        showRadioButtonDialog(StratumNames, StratumId);
//                    } catch (JSONException e) {
//                        e.printStackTrace();
//                    }
//                }, error -> {
//            // 处理错误
//            Log.e("Network Error", "Problem with the server", error);
//        });
        // 添加请求到队列
        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
    }
    private void showRadioButtonDialog(String[] StratumNames, String[] StratumId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("选择所属岩芯")
                .setSingleChoiceItems(StratumNames, checkedItem, (dialog, which) -> checkedItem = which)
                .setPositiveButton("确定", (dialog, which) -> {
                    if (StratumNames.length > 0) {
                        SIDname.setText(StratumNames[checkedItem]);
                        SID = StratumId[checkedItem];   //同步获得ID
                    }
                })
                .setNegativeButton("取消", null);
        AlertDialog dialog = builder.create();
        dialog.show();
    }
    //选择岩芯代码结束  待测试

    private void uploadToInternet() {

        //将edittext转化为String
        String photoName = photo_name.getText().toString().trim();
        String MStart = m_start.getText().toString().trim();
        String MEnd = m_end.getText().toString().trim();
        String MDepth = m_depth.getText().toString().trim();
        String mType = m_type.getText().toString().trim();
        String sid = SIDname.getText().toString().trim();

        int mStart, mEnd, mDepth;

        if (photoName.isEmpty() || MStart.isEmpty() || MEnd.isEmpty() || MDepth.isEmpty()
            || mType.isEmpty() || sid.isEmpty()) {
            Toast.makeText(this, "请填写完整信息", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            mStart = Integer.parseInt(MStart);
            mEnd = Integer.parseInt(MEnd);
            mDepth = Integer.parseInt(MDepth);
            // 在这里使用整数值 number
        } catch (NumberFormatException e) {
            /*处理无法解析为整数的情况
            Toast.makeText(this, "需要填写数字的地方不要瞎jb搞，ok？", Toast.LENGTH_SHORT).show();*/
            Toast.makeText(this, "请填写数字", Toast.LENGTH_SHORT).show();
            return;
        }

        //数据初始化完成
        BitmapDrawable drawable = (BitmapDrawable) image.getDrawable();
        Bitmap bitmap = drawable.getBitmap();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
        byte[] imageBytes = byteArrayOutputStream.toByteArray();

        //将image转化为可上传的字节数组
        //获取token
        SharedPreferences sharedPreferences = getSharedPreferences("MyApplicationJava", MODE_PRIVATE);
        String token = sharedPreferences.getString("token", "");

        /*String imageID = String.valueOf(photo_name.hashCode());
        // 创建Random对象
        Random random = new Random();
        // 生成100到999之间的随机数
        int randomNumber = 100 + random.nextInt(900); // 900为上限(不包括900)，所以100+899=999为最大值
        imageID += randomNumber;        //生成imageID（使用名称的散列+三位随机数拼接出来）*/

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("IMAGE_NAME", photoName);
            jsonObject.put("IMAGE_PATH", imageUploadPath +photoName + ".jpg");
            jsonObject.put("IMAGE_SID", SID);
            jsonObject.put("IMA_START", mStart);
            jsonObject.put("IMA_END", mEnd);
            jsonObject.put("IMA_DEPTH", mDepth);
            jsonObject.put("S_TYPE", mType);
        } catch (JSONException e) {
            Toast.makeText(this, "json出错", Toast.LENGTH_SHORT).show();
            return;
        }   //构建请求body


        JsonObjectRequest jsonObjectRequest = getJsonObjectRequest(jsonObject, token, imageBytes, photoName);
        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
        //请求插入数据到数据库

    }

    @NonNull
    private JsonObjectRequest getJsonObjectRequest(JSONObject jsonObject, String token, final byte[] imageBytes, final String photoName) {
        //String uploadURL = "http://118.178.138.167:3000/post/upload";
        String uploadURL = new ConnectionUrl().getUrl()+"/post/upload";
        return new JsonObjectRequest(Request.Method.POST, uploadURL, jsonObject, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {
                Toast.makeText(TakePhoto.this, "上传数据库成功", Toast.LENGTH_SHORT).show();
                VolleyMultipartRequest volleyMultipartRequest = getVolleyMultipartRequest(imageBytes, photoName);
                MyApplication.getInstance().getRequestQueue().add(volleyMultipartRequest);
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
    }

    @NonNull
    private VolleyMultipartRequest getVolleyMultipartRequest(byte[] imageBytes, String photoName) {
        //String uploadImageURL = "http://118.178.138.167:3000/uploadimage";
        String uploadImageURL = new ConnectionUrl().getUrl()+"/uploadimage";

        return new VolleyMultipartRequest(uploadImageURL, imageBytes, photoName, response -> {
            try {
                String jsonResponse = new String(response.data, HttpHeaderParser.parseCharset(response.headers));
                JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(new JSONObject(jsonResponse));
                JSONObject jsonObject = apiResponse.getData();
                // 从 JSON 对象中获取数据
                String class_indict = jsonObject.getString("class_indict");
                String prob = jsonObject.getString("prob");
                Toast.makeText(this, class_indict+":"+prob, Toast.LENGTH_LONG).show();
            } catch (UnsupportedEncodingException | JSONException e) {
                Log.e("res",e.toString());
            }
            // 返回登录页面
            Intent intent = new Intent(TakePhoto.this, FunctionSelectActivity.class);
            startActivity(intent);
            finish(); // 关闭当前页面
        },
                error -> {
                    String errorMessage = "上载失败：";
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
                    Log.e("RegisterActivity", String.valueOf(error));
                });
//        return new VolleyMultipartRequest(uploadImageURL, imageBytes, photoName, response -> {
//                try {
//                    // 将字节数组转换为字符串
//                    String jsonResponse = new String(response.data, HttpHeaderParser.parseCharset(response.headers));
//                    // 解析 JSON 字符串为 JSON 对象
//                    JSONObject jsonObject = new JSONObject(jsonResponse);
//                    // 从 JSON 对象中获取数据
//                    String class_indict = jsonObject.getString("class_indict");
//                    String prob = jsonObject.getString("prob");
//                    Toast.makeText(this, class_indict+":"+prob, Toast.LENGTH_LONG).show();
//                } catch (UnsupportedEncodingException | JSONException e) {
//                    Log.e("res",e.toString());
//                }
//                // 返回登录页面
//                Intent intent = new Intent(TakePhoto.this, FunctionSelectActivity.class);
//                startActivity(intent);
//                finish(); // 关闭当前页面
//            },
//            error -> {
//                String errorMessage = "上载失败：";
//                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
//                Log.e("RegisterActivity", String.valueOf(error));
//            });
    }

}
