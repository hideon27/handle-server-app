package com.example.myapplicationjava.Fragment;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.example.myapplicationjava.R;
import com.example.myapplicationjava.Tools.SharedPreferencesUtils;
import com.example.myapplicationjava.User.UserInsertStratums;
import com.example.myapplicationjava.User.UserTakePhoto;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.List;


public class Fragment_home extends Fragment {

    private ActivityResultLauncher<Uri> takePictureLauncher;
    private ActivityResultLauncher<Intent> selectFromAlbumLauncher;

    private Uri imageUri;

    private TextView user_operate_inform;
    private ActivityResultLauncher<String[]> permission_request_launch;
    public static final int CAMERA_PERMISSION_REQUEST_CODE = 1;

    private SharedPreferencesUtils sharedPreferencesUtils;

    public Fragment_home() {
        // Required empty public constructor
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {

        sharedPreferencesUtils = new SharedPreferencesUtils(requireContext());

        //在fragment加载完之前就注册回调
        permission_request_launch = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {
                    Boolean cameraPermissionGranted = result.get(Manifest.permission.CAMERA);
                    if (cameraPermissionGranted != null && cameraPermissionGranted) {
                        // 权限被授予，执行需要权限的操作
                        gotPicture();
                    } else {
                        // 权限被拒绝，展示一个Toast或对话框告知用户
                        Toast.makeText(getContext(), "无法打开摄像机", Toast.LENGTH_SHORT).show();
                    }
                });

        takePictureLauncher = registerForActivityResult(new ActivityResultContracts.TakePicture(), result -> {
            if (result) {
                Intent intent = new Intent(requireActivity(), UserTakePhoto.class);
                intent.setData(imageUri);
                startActivity(intent);
            }
        });

        selectFromAlbumLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        // 图片选择成功，获取图片的Uri
                        Uri selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            // 将图片Uri设置到ImageView中
                            Intent intent = new Intent(requireActivity(), UserTakePhoto.class);
                            intent.setData(selectedImageUri);
                            startActivity(intent);
                        }
                    }
                }
        );

        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.user_fragment_home, container, false);

        Button imageButton = view.findViewById(R.id.take_photo);

        Button uploadStratumInfoButton = view.findViewById(R.id.uploadStratumInfoButton);

        Button removeButton = view.findViewById(R.id.user_operate_inform_remove);

        user_operate_inform = view.findViewById(R.id.user_operate_inform);

        removeButton.setOnClickListener(v -> {sharedPreferencesUtils.remove("user_operate_inform");loadAndDisplayRecords();});

        // 注册SharedPreferences的监听器
        SharedPreferencesUtils.registerKeyChangeListener(requireContext());

        loadAndDisplayRecords();

        imageButton.setOnClickListener(v -> {

            String[] choices = {"拍照", "从相册选择"};
            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setTitle("选择图像来源");
            builder.setItems(choices, (dialog, which) -> {
                if (which == 0) {
                    //拍照代码
                    checkPermission();
                } else if (which == 1){
                    //从相册选择代码
                    SelectFromAlbum();
                }
            });
            builder.show();

        });

        uploadStratumInfoButton.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), UserInsertStratums.class);
            startActivity(intent);
        });


        return view;
    }

    private void SelectFromAlbum() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        selectFromAlbumLauncher.launch(intent);
    }

    //检查相机权限
    public void checkPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            //如果没有权限，申请
            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_REQUEST_CODE);
            //设置如果获得权限以后的操作
            permission_request_launch.launch(new String[] {Manifest.permission.CAMERA});

        } else {
            //如果有权限，打开摄像机
            gotPicture();
        }
    }

    public void gotPicture () {
        File imageFile = new File(requireActivity().getExternalFilesDir(null), "output_image1.jpg");
        imageUri = FileProvider.getUriForFile(requireContext(), "com.example.myapplicationjava.fileprovider", imageFile);
        takePictureLauncher.launch(imageUri);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // 注销监听器
        SharedPreferencesUtils.unregisterKeyChangeListener(requireContext());
    }

    @Override
    public void onResume() {
        super.onResume();
        // 检查特定 key 是否发生变化
        if (SharedPreferencesUtils.hasKeyChanged("user_operate_inform")) {
            loadAndDisplayRecords();
            // 重置变化标志
            SharedPreferencesUtils.resetKeyChangedFlag("user_operate_inform");
        }
    }

    private void loadAndDisplayRecords() {
        List<JSONObject> records = sharedPreferencesUtils.getStringJson("user_operate_inform");
        if (records != null) {
            StringBuilder informText = new StringBuilder();
            for (JSONObject record : records) {
                try {
                    informText.append(record.getString("timestamp")); // 修正字段名称
                    informText.append(" - ").append(record.getString("message")).append("\n");
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            user_operate_inform.setText(informText.toString());
        }
    }

}