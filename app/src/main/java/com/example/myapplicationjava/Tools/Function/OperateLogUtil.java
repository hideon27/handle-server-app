package com.example.myapplicationjava.Tools.Function;

import android.util.Log;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.myapplicationjava.Tools.MyApplication;

import org.json.JSONArray;
import org.json.JSONObject;

public class OperateLogUtil {
    private String userId;
    private String operationType;
    private String operationContent;
    private String operationResult;
    public OperateLogUtil(){
        this.userId = "";
        this.operationType = "";
        this.operationContent = "";
        this.operationResult = "";
    }
    public OperateLogUtil(String userId,String operationType,String operationContent,String operationResult){
        this.userId = userId;
        this.operationType = operationType;
        this.operationContent = operationContent;
        this.operationResult = operationResult;
    }
    public void insertOperateLog(){
        String url = new ConnectionUrl().getUrl()+"/log/operation";
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("userId", userId);
            jsonObject.put("operationType", operationType);
            jsonObject.put("operationContent", operationContent);
            jsonObject.put("operationResult", operationResult);
        } catch (Exception e) {
            e.printStackTrace();
        }
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, jsonObject, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {
                Log.i("Success", "Success message: " + apiResponse.getErrorMessage());
            }
            else {
                Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
            }
        }, error -> {
            Log.e("HTTP Error", error.toString());
        });
        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
    }


    public interface OperateLogCallback {
        void onResult(String result);
    }

    public void getOperateLog(String queryUserId, OperateLogCallback callback) {
        String url = new ConnectionUrl().getUrl() + "/log/query";
        if (queryUserId != null && !queryUserId.equals("")) {
            url += "?userId=" + queryUserId;
        }
        final StringBuilder result = new StringBuilder();
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null, response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {
                try {
                    JSONArray resultArray = apiResponse.getData().getJSONArray("result");
                    for (int i = 0; i < resultArray.length(); i++) {
                        JSONObject jsonObject1 = resultArray.getJSONObject(i);
                        String userId = jsonObject1.getString("userId");
                        String operationType = jsonObject1.getString("operationType");
                        String operationContent = jsonObject1.getString("operationContent");
                        String operationResult = jsonObject1.getString("operationResult");
                        result.append(operationContent).append("\n");
                    }
                } catch (Exception e) {
                    Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
                }
            } else {
                Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
            }
            callback.onResult(result.toString());
        }, error -> {
            Log.e("HTTP Error", error.toString());
        });
        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
    }

}
