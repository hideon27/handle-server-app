package com.example.myapplicationjava.main_ui;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;
import com.example.myapplicationjava.R;
import com.example.myapplicationjava.TakePhoto;
import androidx.core.content.FileProvider;
import java.io.File;


public class Fragment_home extends Fragment {

    private ActivityResultLauncher<Uri> takePictureLauncher;
    private ActivityResultLauncher<Intent> selectFromAlbumLauncher;

    private Uri imageUri;
    private ActivityResultLauncher<String[]> permission_request_launch;
    public static final int CAMERA_PERMISSION_REQUEST_CODE = 1;

    public Fragment_home() {
        // Required empty public constructor
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {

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
                Intent intent = new Intent(requireActivity(), TakePhoto.class);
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
                            Intent intent = new Intent(requireActivity(), TakePhoto.class);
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

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        ImageButton imageButton = view.findViewById(R.id.take_photo);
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

}