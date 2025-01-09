package com.example.myapplicationjava.Tools.Function;

import org.json.JSONException;
import org.json.JSONObject;

public class JsonResponseHandler {

    public static class ApiResponse {
        private boolean success;
        private String errorMessage;
        private JSONObject data;

        public ApiResponse(boolean success, String errorMessage, JSONObject data) {
            this.success = success;
            this.errorMessage = errorMessage;
            this.data = data;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public JSONObject getData() {
            return data;
        }
    }

    public static ApiResponse parseResponse(JSONObject response) {
        boolean success = false;
        String errorMessage = null;
        JSONObject data = null;

        try {
            success = response.getBoolean("success");
            errorMessage = response.optString("errormsg", null); // 使用 optString 避免 JSONException
            data = response.optJSONObject("data"); // 使用 optJSONObject 避免 JSONException
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return new ApiResponse(success, errorMessage, data);
    }
}