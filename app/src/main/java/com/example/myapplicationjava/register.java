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
import com.android.volley.toolbox.StringRequest;
import com.example.myapplicationjava.tools.MyApplication;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import androidx.appcompat.app.AlertDialog;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.nio.charset.StandardCharsets;

public class register extends AppCompatActivity {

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

        //String url = "http://118.178.138.167:3000/getEngineeringTeamName";
        String url = new ConnectionUrl().getUrl()+"/getEngineeringTeamName";

        // 创建StringRequest来发送请求
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
            response -> {

                try {
                    //这里没有执行
                    JSONArray jsonArray = new JSONArray(response);
                    String[] teamNames = new String[jsonArray.length()];
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        teamNames[i] = jsonObject.getString("engineering_team_name");
                    }
                    // 在数据准备好后显示对话框
                    showRadioButtonDialog(teamNames);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }, error -> {
            // 处理错误
            Log.e("Network Error", "Problem with the server", error);
        });

        // 添加请求到队列
        MyApplication.getInstance().getRequestQueue().add(stringRequest);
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

        //String registerUrl = "http://118.178.138.167:3000/post/register";    //注册请求的Url
        String registerUrl = new ConnectionUrl().getUrl()+"/post/register";


        String username = editTextUsername.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();
        String name = editTextName.getText().toString().trim();
        String sex;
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
        } else {
            Toast.makeText(this,"请选择性别",Toast.LENGTH_SHORT).show();
            return;
        }


        // 检查信息是否合法
        if (username.isEmpty() || password.isEmpty() || name.isEmpty() || number.isEmpty() ||
                id.isEmpty() || email.isEmpty() || tel.isEmpty() || en.isEmpty()) {
            Toast.makeText(this, "请填写完整信息", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 8 || password.length() > 20) {
            Toast.makeText(this, "密码长度应为8~20位", Toast.LENGTH_SHORT).show();
            return;
        }

        if (id.length() != 18) {
            Toast.makeText(this, "身份证号应为18位", Toast.LENGTH_SHORT).show();
            return;
        }

        if (username.length() < 8 || username.length() > 10) {
            Toast.makeText(this, "用户名长度应为8~10位", Toast.LENGTH_SHORT).show();
            return;
        }

        if (email.length() > 40) {
            Toast.makeText(this, "邮箱长度过长", Toast.LENGTH_SHORT).show();
            return;
        }

        if (tel.length() > 15) {
            Toast.makeText(this, "电话号码长度过长", Toast.LENGTH_SHORT).show();
            return;
        }

        if (name.length() > 25) {
            Toast.makeText(this, "名字长度过长", Toast.LENGTH_SHORT).show();
            return;
        }


        // 构造 JSON 请求体
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("username", username);
            jsonObject.put("password", password);
            jsonObject.put("name", name);
            jsonObject.put("sex", sex);
            jsonObject.put("number", number);
            jsonObject.put("id", id);
            jsonObject.put("email", email);
            jsonObject.put("tel", tel);
            jsonObject.put("en", en);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // 发送注册请求
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, registerUrl, jsonObject,
            response -> {

                String message = null;
                try {
                    message = response.getString("message");
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }

                // 处理注册成功的响应
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                // 返回登录页面
                Intent intent = new Intent(this, Login.class);
                startActivity(intent);
                finish(); // 关闭当前页面

            }, error -> {

                String errorMessage = "注册失败：";
                if (error.networkResponse != null) {
                    try {
                        // 尝试从错误响应体中解析JSON
                        String responseBody = new String(error.networkResponse.data, StandardCharsets.UTF_8);
                        JSONObject errorObject = new JSONObject(responseBody);
                        // 获取服务器返回的错误消息
                        errorMessage += errorObject.getString("message");
                    } catch (JSONException e) {
                        // 如果解析JSON失败或字符编码问题
                        errorMessage += "无法解析错误消息";
                    }
                } else {
                    // 如果没有网络响应体，使用VolleyError的消息
                    errorMessage += error.getMessage();
                }

                Toast.makeText(register.this, errorMessage, Toast.LENGTH_SHORT).show();
                Log.e("RegisterActivity", errorMessage);
            });

        // 将请求添加到请求队列中
        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
    }

}