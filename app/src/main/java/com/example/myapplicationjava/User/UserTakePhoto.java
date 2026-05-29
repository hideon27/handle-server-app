package com.example.myapplicationjava.User;


import android.Manifest;
import android.app.Activity;
import android.content.Intent;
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

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.myapplicationjava.R;
import com.example.myapplicationjava.Tools.Function.AlertDialogUtil;
import com.example.myapplicationjava.Tools.Function.CheckIntegrityUtil;
import com.example.myapplicationjava.Tools.Function.ConnectionUrl;
import com.example.myapplicationjava.Tools.Function.CoreTypeMapper;
import com.example.myapplicationjava.Tools.Function.JsonResponseHandler;
import com.example.myapplicationjava.Tools.MyApplication;
import com.example.myapplicationjava.Tools.Function.SharedPreferencesUtils;
import com.example.myapplicationjava.VelloyTool.VolleyMultipartRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;


public class UserTakePhoto extends AppCompatActivity {

    private final int CAMERA_PERMISSION_REQUEST_CODE = 101;

    private int checkedItem = 0; // 岩芯默认选中的item
    private Uri imageUri;
    private ImageView image;
    private String token,currentAccount,picture_default_name;
    private String stratum_id_array[],stratum_name_array[],stratum_len_array[];//岩柱id、name、len记录
    //五个按钮的控件
    private Button uploadPhotoButton, takePhotoButton, detectPicture, upload, SID_choose,userTakePhotoInsertStratumButton,imageUpload;
    //所有edittext的控件
    private EditText photo_name, m_start, m_end, m_depth, m_type, SIDname, stratum_len;

    private SharedPreferencesUtils sharedPreferencesUtils;
    String SID;
    private String detectedSegTypeCode = "";

    //拍照的launcher
    private ActivityResultLauncher<Uri> takePictureLauncher;

    private ActivityResultLauncher<Intent> uploadPictureLauncher;

    private ActivityResultLauncher<String[]> permission_request_launch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.user_take_photo);
        sharedPreferencesUtils = new SharedPreferencesUtils(this);

        image = findViewById(R.id.tp_picture);
        image.setImageURI(getIntent().getData());

        uploadPhotoButton = findViewById(R.id.tp_reload_from_album);
        takePhotoButton = findViewById(R.id.tp_re_picture);
        imageUpload = findViewById(R.id.tp_upload_picture);
        detectPicture = findViewById(R.id.detect);
        upload = findViewById(R.id.submit_picture);
        SID_choose = findViewById(R.id.SID_Choose);
        SID_choose.setEnabled(false);
        userTakePhotoInsertStratumButton = findViewById(R.id.userTakePhotoInsertStratumButton);
        //拿到按钮控件对象

        photo_name = findViewById(R.id.photo_name);
        m_start = findViewById(R.id.m_start);
        m_end = findViewById(R.id.m_end);
        m_depth = findViewById(R.id.m_depth);
        m_type = findViewById(R.id.m_type);
        SIDname = findViewById(R.id.SID);
        stratum_len = findViewById(R.id.stratum_len);
        //edittext控件对象

        //photo_name 定义规则  获取token
        token = sharedPreferencesUtils.getString("token", "");
        currentAccount = sharedPreferencesUtils.getString("currentAccount", "");

        picture_default_name = currentAccount + new SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(new Date());


        imageUpload.setOnClickListener(v -> {
            // 处理时间监测
            long startTime = System.currentTimeMillis(); // 获取当前时间戳

            // 先改变按钮样式，使其看起来处于不可点击状态（比如改变背景颜色、文字颜色等，这里以改变背景颜色为例）
            imageUpload.setBackground(ContextCompat.getDrawable(this, R.drawable.button_gray));  // 设置一个表示不可点击的背景颜色，需在colors.xml中定义该颜色资源
            imageUpload.setTextColor(ContextCompat.getColor(this, R.color.white));  // 可选，改变文字颜色使其看起来更像不可点击状态，同样需定义对应颜色资源
            imageUpload.setEnabled(false);  // 设置按钮不可点击
            String uploadImageURL = new ConnectionUrl().getUrl()+"/image/upload";
            BitmapDrawable drawable = (BitmapDrawable) image.getDrawable();
            Bitmap bitmap = drawable.getBitmap();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
            byte[] imageBytes = byteArrayOutputStream.toByteArray();
            VolleyMultipartRequest volleyMultipartRequest = new VolleyMultipartRequest(uploadImageURL, imageBytes, picture_default_name, response -> {
                try {
                    long endTime = System.currentTimeMillis(); // 获取当前时间戳
                    long elapsedTime = endTime - startTime; // 计算 API 请求所用的时间
                    Log.d("Image Size", "上传图片大小： " + imageBytes.length / 1024 + " KB");
                    Log.d("API Request Time", "API 请求所用时间： " + elapsedTime + " ms");

                    String jsonResponse = new String(response.data, HttpHeaderParser.parseCharset(response.headers));
                    JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(new JSONObject(jsonResponse));
                    if(apiResponse.isSuccess()){
                        Toast.makeText(this, "上传图片成功", Toast.LENGTH_SHORT).show();
                    }
                    else {
                        Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
                        Toast.makeText(this, apiResponse.getErrorMessage(), Toast.LENGTH_SHORT).show();
                    }
                } catch (UnsupportedEncodingException | JSONException e) {
                    e.printStackTrace();
                } finally {
                    // 最终变为原来的样式
                    restoreImagePictureButton();
                }
            }, error -> {
                Log.e("HTTP Error", error.toString());
                Toast.makeText(this, error.toString(), Toast.LENGTH_SHORT).show();
                restoreImagePictureButton();
            });
            MyApplication.getInstance().getRequestQueue().add(volleyMultipartRequest);
        });

        detectPicture.setOnClickListener(v -> {
            // 先改变按钮样式，使其看起来处于不可点击状态（比如改变背景颜色、文字颜色等，这里以改变背景颜色为例）
            detectPicture.setBackground(ContextCompat.getDrawable(this, R.drawable.button_gray));  // 设置一个表示不可点击的背景颜色，需在colors.xml中定义该颜色资源
            detectPicture.setTextColor(ContextCompat.getColor(this, R.color.white));  // 可选，改变文字颜色使其看起来更像不可点击状态，同样需定义对应颜色资源
            detectPicture.setEnabled(false);  // 设置按钮不可点击
            String uploadImageURL = new ConnectionUrl().getUrl()+"/image/process?image_id="+picture_default_name;
            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, uploadImageURL, null, response -> {
                try {
                    JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
                    if(apiResponse.isSuccess()){
                        detectedSegTypeCode = parseClassIndict(apiResponse.getData() == null ? null : apiResponse.getData().opt("class_indict"));
                        if (detectedSegTypeCode.isEmpty()) {
                            Toast.makeText(this, "未获取到识别类型", Toast.LENGTH_SHORT).show();
                        } else {
                            m_type.setText(CoreTypeMapper.toDisplayName(detectedSegTypeCode));
                        }
                    }
                    else {
                        Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
                        Toast.makeText(this, apiResponse.getErrorMessage(), Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    // 最终变为原来的样式
                    restoreDetectPictureButton();
                }
            }, error -> {
                Log.e("HTTP Error", error.toString());
                Toast.makeText(this, error.toString(), Toast.LENGTH_SHORT).show();
                restoreDetectPictureButton();
            });
            // 设置自定义超时时间
            int timeoutMs = 30000; // 30 秒超时
            int maxRetries = 1; // 最大重试次数
            float backoffMultiplier = 1.0f; // 退避乘数
            jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                    timeoutMs,
                    maxRetries,
                    backoffMultiplier
            ));
            MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
        });


        //默认获取岩柱信息
        getStratumName();
        SID_choose.setOnClickListener(v -> {
            if (stratum_name_array == null || stratum_id_array == null || stratum_len_array == null || stratum_name_array.length == 0) {
                Toast.makeText(this, "岩柱列表加载中，请稍后再试", Toast.LENGTH_SHORT).show();
                return;
            }
            showRadioButtonSearchDialog(stratum_name_array, stratum_id_array,stratum_len_array,SIDname,stratum_len);
        }); //岩芯选择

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

        userTakePhotoInsertStratumButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, UserInsertStratums.class);
            startActivity(intent);
        });

    }


    private void restoreDetectPictureButton() {
        detectPicture.setBackground(ContextCompat.getDrawable(this, R.drawable.button_blue));
        detectPicture.setTextColor(ContextCompat.getColor(this, R.color.white));
        detectPicture.setEnabled(true);
    }
    private void restoreImagePictureButton() {
        imageUpload.setBackground(ContextCompat.getDrawable(this, R.drawable.button_blue));
        imageUpload.setTextColor(ContextCompat.getColor(this, R.color.white));
        imageUpload.setEnabled(true);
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
                    JSONArray jsonArray = apiResponse.getData() == null ? null : apiResponse.getData().optJSONArray("result");
                    if (jsonArray == null) {
                        Toast.makeText(this, "岩柱列表数据为空", Toast.LENGTH_SHORT).show();
                        return;
                    }
//                    String[] StratumNames = new String[jsonArray.length()];
//                    String[] StratumId = new String[jsonArray.length()];
//                    String[] StratumLen = new String[jsonArray.length()];
                    //全局变量存储信息
                    List<String> stratumNameList = new ArrayList<>();
                    List<String> stratumIdList = new ArrayList<>();
                    List<String> stratumLenList = new ArrayList<>();

                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.optJSONObject(i);
                        if (jsonObject == null) {
                            continue;
                        }
//                        StratumNames[i] = jsonObject.getString("stratumName");
//                        StratumId[i] = jsonObject.getString("stratumId");
//                        StratumLen[i] = jsonObject.getString("stratumLen");

                        String stratumName = jsonObject.optString("stratumName", "");
                        String stratumId = jsonObject.optString("stratumId", "");
                        String stratumLen = jsonObject.optString("stratumLen", "");
                        if (stratumName.isEmpty() || stratumId.isEmpty()) {
                            continue;
                        }

                        stratumNameList.add(stratumName);
                        stratumIdList.add(stratumId);
                        stratumLenList.add(stratumLen);
                    }
                    stratum_name_array = stratumNameList.toArray(new String[0]);
                    stratum_id_array = stratumIdList.toArray(new String[0]);
                    stratum_len_array = stratumLenList.toArray(new String[0]);
                    SID_choose.setEnabled(stratum_name_array.length > 0);
                    if (stratum_name_array.length == 0) {
                        Toast.makeText(this, "没有可选择的岩柱", Toast.LENGTH_SHORT).show();
                    }
//                    showRadioButtonDialog(StratumNames, StratumId, StratumLen);
//                    showRadioButtonSearchDialog(StratumNames, StratumId,StratumLen,SIDname,stratum_len);

                } catch (Exception e) {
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
            SID_choose.setEnabled(false);
        });
        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
    }


    private void showRadioButtonSearchDialog(String [] SelectNames, String[] SelectId,String[] SelectId2,EditText editText,EditText editText2) {
        // 在你的Activity或Fragment中调用
        AlertDialogUtil.showGenericSearchableSelectionDialog(
                this,
                SelectNames,
                R.layout.alert_dialog_search_select,
                R.id.alertDialogSearchEditText,
                R.id.alertDialogSearchListView,
                selectedName -> {
                    int position = -1;
                    for (int i = 0; i < SelectNames.length; i++) {
                        if (SelectNames[i].equals(selectedName)) {
                            position = i;
                            break;
                        }
                    }
                    if (position >= 0 && position < SelectId.length) {
                        editText.setText(SelectId[position]);
                        SID = SelectId[position];
                    }
                    if (position >= 0 && position < SelectId2.length) {
                        editText2.setText(SelectId2[position]); // 更新EditText内容
                    }
                }
        );
    }


    private void showRadioButtonDialog(String[] StratumNames, String[] StratumId, String[] StratumLen) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("选择所属岩柱")
                .setSingleChoiceItems(StratumNames, checkedItem, (dialog, which) -> checkedItem = which)
                .setPositiveButton("确定", (dialog, which) -> {
                    if (StratumNames.length > 0) {
                        SIDname.setText(StratumNames[checkedItem]);
                        stratum_len.setText(StratumLen[checkedItem]);
                        SID = StratumId[checkedItem];   //同步获得ID
                    }
                })
                .setNegativeButton("取消", null);
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void uploadToInternet() {

        //将edittext转化为String
        String photoName = photo_name.getText().toString().trim();
        String MStart = m_start.getText().toString().trim();
        String MEnd = m_end.getText().toString().trim();
        String MDepth = m_depth.getText().toString().trim();
        String mTypeInput = m_type.getText().toString().trim();
        String mType = getSegTypeForSubmit(mTypeInput);
        String sid = SIDname.getText().toString().trim();
        String stratumLen = stratum_len.getText().toString().trim();

        double mStart, mEnd, mDepth;

        if (photoName.isEmpty() || MStart.isEmpty() || MEnd.isEmpty() || MDepth.isEmpty()
            || mType.isEmpty() || sid.isEmpty()) {
            Toast.makeText(this, "请填写完整信息", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            mStart = Double.parseDouble(MStart);
            mEnd = Double.parseDouble(MEnd);
            mDepth = Double.parseDouble(MDepth);
            // 在这里使用整数值 number
        } catch (NumberFormatException e) {
            Toast.makeText(this, "请填写数字", Toast.LENGTH_SHORT).show();
            return;
        }

        if(stratum_id_array == null || Arrays.stream(stratum_id_array).noneMatch(sid::equals)) {
            Toast.makeText(this, "岩柱不在数据库内，请先插入", Toast.LENGTH_SHORT).show();
            return;
        }



        //数据初始化完成
        BitmapDrawable drawable = (BitmapDrawable) image.getDrawable();
        Bitmap bitmap = drawable.getBitmap();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
        byte[] imageBytes = byteArrayOutputStream.toByteArray();
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("IMAGE_ID", picture_default_name);
            jsonObject.put("IMAGE_NAME", photoName);
            //这里路径无所为null都可 具体路径后端管理
//            jsonObject.put("IMAGE_PATH", imageUploadPath +photoName + ".jpg");
            jsonObject.put("STRATUM_ID", SID);
            jsonObject.put("STRATUM_LEN",stratumLen);
            jsonObject.put("SEG_START", mStart);
            jsonObject.put("SEG_END", mEnd);
            jsonObject.put("SEG_LEN", mDepth);
            jsonObject.put("SEG_TYPE", mType);
        } catch (JSONException e) {
            Toast.makeText(this, "json出错", Toast.LENGTH_SHORT).show();
            return;
        }   //构建请求body


        JsonObjectRequest jsonObjectRequest = getJsonObjectRequest(jsonObject, token, imageBytes, photoName);
        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
        //请求插入数据到数据库

    }

    private String getSegTypeForSubmit(String typeText) {
        String detectedDisplayName = CoreTypeMapper.toDisplayName(detectedSegTypeCode);
        if (!detectedSegTypeCode.isEmpty() && detectedDisplayName.equals(typeText)) {
            return detectedSegTypeCode;
        }
        return typeText;
    }

    private String parseClassIndict(Object classIndict) {
        if (classIndict == null || JSONObject.NULL.equals(classIndict)) {
            return "";
        }
        if (classIndict instanceof JSONObject) {
            JSONObject jsonObject = (JSONObject) classIndict;
            // TODO: 后端文档中 class_indict 示例是对象，需人工确认对象内真实编码字段名。
            String[] possibleKeys = {"code", "type", "label", "class", "result"};
            for (String key : possibleKeys) {
                String value = jsonObject.optString(key, "");
                if (!value.isEmpty()) {
                    return value;
                }
            }
            Iterator<String> keys = jsonObject.keys();
            if (keys.hasNext()) {
                return jsonObject.optString(keys.next(), "");
            }
            return "";
        }
        return String.valueOf(classIndict);
    }

    @NonNull
    private JsonObjectRequest getJsonObjectRequest(JSONObject jsonObject, String token, final byte[] imageBytes, final String photoName) {
        String uploadURL = new ConnectionUrl().getUrl()+"/post/upload";
        return new JsonObjectRequest(Request.Method.POST, uploadURL, jsonObject, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {

                CheckIntegrityUtil checkIntegrityUtil = new CheckIntegrityUtil(this,SID,"上传数据库成功，完整性：",
                        photo_name.getText().toString().trim()+"已上传;岩柱" +SIDname.getText().toString().trim()+"完整性:","上传岩芯图片");
                checkIntegrityUtil.checkStratumIntegrity(() -> {
                    Intent intent = new Intent(UserTakePhoto.this, UserFunctionSelect.class);
                    startActivity(intent);
                    finish(); // 关闭当前页面
                });

            } else {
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

}
