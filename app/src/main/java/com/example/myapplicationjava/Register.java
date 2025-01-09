package com.example.myapplicationjava;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.myapplicationjava.Tools.Function.AlertDialogUtil;
import com.example.myapplicationjava.Tools.Function.ConnectionUrl;
import com.example.myapplicationjava.Tools.Function.JsonResponseHandler;
import com.example.myapplicationjava.Tools.MyApplication;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import androidx.appcompat.app.AlertDialog;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class Register extends AppCompatActivity {

    private EditText editTextUsername, editTextPassword, editTextName, editTextNumber, editTextID, editTextEmail, editTextTel, editTextEn;
    private Button buttonRegister, choose_En;
    private RadioGroup radioGroupSex;
    private int checkedItem = 0; // 默认选中的item


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.register);


        editTextEn = findViewById(R.id.editTextEn);


        choose_En = findViewById(R.id.choose_en);
        //选择工程队
        choose_En.setOnClickListener(v -> getTeamsName());
        //获取其余信息
        editTextUsername = findViewById(R.id.editTextUsername);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextName = findViewById(R.id.editTextName);
        editTextNumber = findViewById(R.id.editTextNumber);
        editTextID = findViewById(R.id.editTextID);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextTel = findViewById(R.id.editTextTel);
        buttonRegister = findViewById(R.id.buttonRegister);
        radioGroupSex = findViewById(R.id.radioGroupSex);


        buttonRegister.setOnClickListener(v -> registerForUser());  //注册按钮

    }


    //显示单选框
    private void getTeamsName() {

        String url = new ConnectionUrl().getUrl()+"/getEngineeringTeamName";

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
            response -> {
                JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
                if (apiResponse.isSuccess()) {
                    try {
                        JSONArray jsonArray = apiResponse.getData().getJSONArray("result");
                        String[] teamNames = new String[jsonArray.length()];
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            teamNames[i] = jsonObject.getString("engineeringTeamName");
                    }

                        //showRadioButtonDialog(teamNames);
                        showRadioButtonSearchDialog(teamNames, teamNames, editTextEn);


                } catch (JSONException e) {
                    e.printStackTrace();
                }}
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


    private void showRadioButtonSearchDialog(String [] SelectNames, String[] SelectId,EditText editText) {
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
                        editText.setText(SelectId[position]); // 更新EditText内容
                    }
                }
        );
    }

    private void showRadioButtonDialog(String[] teams) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("选择所属工程队")
                .setSingleChoiceItems(teams, checkedItem, (dialog, which) -> checkedItem = which)
                .setPositiveButton("确定", (dialog, which) -> {
                    EditText editTextEn = findViewById(R.id.editTextEn);
                    if (teams.length > 0) {
                        editTextEn.setText(teams[checkedItem]);
                    }
                })
                .setNegativeButton("取消", null);
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    //实现注册功能的函数
    private void registerForUser() {

        String registerUrl = new ConnectionUrl().getUrl()+"/post/register";
        String username = editTextUsername.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();
        String name = editTextName.getText().toString().trim();
        String sex = "";
        String number = editTextNumber.getText().toString().trim();
        String id = editTextID.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String tel = editTextTel.getText().toString().trim();
        String en = editTextEn.getText().toString().trim();
        //获取性别
        int selectedId = radioGroupSex.getCheckedRadioButtonId();
        if (selectedId != -1) {
            // 如果有选中的 RadioButton
            RadioButton selectedRadioButton = findViewById(selectedId);
            sex = selectedRadioButton.getText().toString();
        }
//        else {
//            Toast.makeText(this,"请选择性别",Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        // 检查信息是否合法
//        if (username.isEmpty() || password.isEmpty() || name.isEmpty() || number.isEmpty() ||
//                id.isEmpty() || email.isEmpty() || tel.isEmpty() || en.isEmpty()) {
//            Toast.makeText(this, "请填写完整信息", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        if (password.length() < 8 || password.length() > 20) {
//            Toast.makeText(this, "密码长度应为8~20位", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        if (id.length() != 18) {
//            Toast.makeText(this, "身份证号应为18位", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        if (username.length() < 2 || username.length() > 12) {
//            Toast.makeText(this, "用户名长度应为2~12位", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        if (email.length() > 40) {
//            Toast.makeText(this, "邮箱长度过长", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        if (tel.length() > 15) {
//            Toast.makeText(this, "电话号码长度过长", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        if (name.length() > 25) {
//            Toast.makeText(this, "名字长度过长", Toast.LENGTH_SHORT).show();
//            return;
//        }
        if(username.isEmpty()||password.isEmpty()){
            Toast.makeText(this, "用户名或密码为空", Toast.LENGTH_SHORT).show();
            return;
        }


        // 构造 JSON 请求体
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("username", username);
            jsonObject.put("password", password);
            if (!name.isEmpty()) jsonObject.put("name", name);
            if (!password.isEmpty()) jsonObject.put("sex", sex);
            if (!number.isEmpty()) jsonObject.put("number", number);
            if (!id.isEmpty()) jsonObject.put("id", id);
            if (!email.isEmpty()) jsonObject.put("email", email);
            if (!tel.isEmpty()) jsonObject.put("tel", tel);
            if (!en.isEmpty()) jsonObject.put("en", en);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // 发送注册请求
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, registerUrl, jsonObject,
            response -> {
                String message = null;
                JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
                if (apiResponse.isSuccess()) {
                    try {
                        message = apiResponse.getData().getString("result");
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, Login.class);
                    startActivity(intent);
                    finish();
                } else {
                    Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
                    Toast.makeText(this, apiResponse.getErrorMessage(), Toast.LENGTH_SHORT).show();
                }
            }, error -> {
            Log.e("HTTP Error", error.toString());
            Toast.makeText(this, error.toString(), Toast.LENGTH_SHORT).show();
            });
        // 将请求添加到请求队列中
        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
    }

}