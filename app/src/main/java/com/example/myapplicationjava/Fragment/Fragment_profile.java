package com.example.myapplicationjava.Fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.myapplicationjava.R;
import com.example.myapplicationjava.Tools.Function.ConnectionUrl;
import com.example.myapplicationjava.Tools.Function.JsonResponseHandler;
import com.example.myapplicationjava.Tools.Function.OperateLogUtil;
import com.example.myapplicationjava.Tools.MyApplication;
import com.example.myapplicationjava.Tools.Function.SharedPreferencesUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;


public class Fragment_profile extends Fragment {


    private View root;
    private TextView tvName,tvAccount,tvEmail,tvTel,tvRegDate,tvNum,tvOperateLog;
    private String id="";
    private SharedPreferencesUtils sharedPreferencesUtils;
    public Fragment_profile() {

    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sharedPreferencesUtils = new SharedPreferencesUtils(getActivity());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        if (root == null) {
            root = inflater.inflate(R.layout.user_fragment_profile, container, false);
        }
        // Inflate the layout for this fragment
        tvName = root.findViewById(R.id.tvName);
        tvAccount = root.findViewById(R.id.tvAccount);
        tvEmail = root.findViewById(R.id.tvEmail);
        tvTel = root.findViewById(R.id.tvTel);
        tvRegDate = root.findViewById(R.id.tvRegDate);
        tvNum = root.findViewById(R.id.tvNum);
        tvOperateLog = root.findViewById(R.id.tvOperateLog);
        profile();



        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        profile();
    }

    public void profile(){
        String token = sharedPreferencesUtils.getString("token", "");
        String Url = new ConnectionUrl().getUrl()+"/userinfo";
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, Url,null, response -> {
                JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
                if (apiResponse.isSuccess()) {
                    try {

                        tvName.setText(apiResponse.getData().getJSONObject("result").getString("uName"));
                        tvAccount.setText(apiResponse.getData().getJSONObject("result").getString("uAccount"));
                        tvEmail.setText(apiResponse.getData().getJSONObject("result").getString("uEmail"));
                        tvTel.setText(apiResponse.getData().getJSONObject("result").getString("uTel"));
                        id = apiResponse.getData().getJSONObject("result").getString("id");

                        new OperateLogUtil().getOperateLog(id,result1 ->{
                            tvOperateLog.setText(result1);
                        });

                        try {
                            // 先将字符串解析成Date对象，这里要注意时区等问题，原字符串中带有时区信息
                            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
                            Date date = inputFormat.parse(apiResponse.getData().getJSONObject("result").getString("uRegdate"));
                            // 再定义输出格式
                            SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            String formattedDateTime = outputFormat.format(date);
                            tvRegDate.setText(formattedDateTime);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        //tvRegDate.setText(apiResponse.getData().getJSONObject("result").getString("uRegdate"));
                        tvNum.setText(apiResponse.getData().getJSONObject("result").getString("uNum"));
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                } else {
                    //200的登录失败处理
                    Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
                    Toast.makeText(getActivity(), apiResponse.getErrorMessage(), Toast.LENGTH_SHORT).show();
                }
            }, error -> {
                Log.e("HTTP Error", error.toString());
                Toast.makeText(getActivity(), error.toString(), Toast.LENGTH_SHORT).show();
            }) {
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