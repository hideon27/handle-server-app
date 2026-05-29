package com.example.myapplicationjava.Tools.Function;

import org.json.JSONException;
import org.json.JSONObject;

public class JsonResponseHandler {

    public static class ApiResponse {
        private boolean success;
        private String errorMessage;
        private JSONObject data;
        private Object rawData;

        public ApiResponse(boolean success, String errorMessage, JSONObject data, Object rawData) {
            this.success = success;
            this.errorMessage = errorMessage;
            this.data = data;
            this.rawData = rawData;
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

        public Object getRawData() {
            return rawData;
        }

        public String getDataString() {
            return rawData == null ? null : String.valueOf(rawData);
        }
    }

    public static ApiResponse parseResponse(JSONObject response) {
        boolean success = false;
        String errorMessage = null;
        JSONObject data = null;
        Object rawData = null;

        try {
            if (response.has("success")) {
                success = response.getBoolean("success");
                errorMessage = response.optString("errormsg", null);
                rawData = response.opt("data");
                data = response.optJSONObject("data");
            } else {
                success = response.optBoolean("state", false);
                errorMessage = response.optString("msg", null);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return new ApiResponse(success, errorMessage, data, rawData);
    }
}
