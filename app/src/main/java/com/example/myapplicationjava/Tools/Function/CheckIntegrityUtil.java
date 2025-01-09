package com.example.myapplicationjava.Tools.Function;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.myapplicationjava.Tools.MyApplication;
import com.example.myapplicationjava.User.UserTakePhoto;

import org.json.JSONException;

import java.util.Objects;

public class CheckIntegrityUtil {
    private SharedPreferencesUtils sharedPreferencesUtils;
    private String user_operate_inform,toast,SID,operateType;
    private Context context;

    public CheckIntegrityUtil(Context context,String SID,String toast,String user_operate_inform,String operateType) {
        sharedPreferencesUtils = new SharedPreferencesUtils(context);
        this.context = context;
        this.SID = SID;
        this.toast = toast;
        this.user_operate_inform = user_operate_inform;
        this.operateType = operateType;
    }
    public void checkStratumIntegrity(OnDataSavedCallback callback) {
        String checkUrl = new ConnectionUrl().getUrl()+"/get/checkStratumIntegrity_trigger?stratumId=" + SID;

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, checkUrl, null , response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {
                String isValid = "";
                try{
                    isValid = apiResponse.getData().getJSONObject("result").getString("isValid");
                    if(!Objects.equals(toast, "") &&!toast.isEmpty()) Toast.makeText(context, toast+isValid, Toast.LENGTH_SHORT).show();
                    sharedPreferencesUtils.putStringJson("user_operate_inform", user_operate_inform+isValid);
                    //插入日志记录
                    OperateLogUtil operateLogUtil = new OperateLogUtil(sharedPreferencesUtils.getString("userId", ""),
                            operateType,user_operate_inform+isValid,"200");
                    sharedPreferencesUtils.getString("userId", "");
                    operateLogUtil.insertOperateLog();

                }catch (JSONException e){
                    Log.i("No Data", "No Data");
                }
            }
            else {
                Log.i("Error", "Error message: " + apiResponse.getErrorMessage());
            }
            if(callback != null) callback.onDataSaved();
        }, error -> {
            Log.e("HTTP Error", error.toString());
        });
        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
    }
    public interface OnDataSavedCallback {
        void onDataSaved();
    }
}
