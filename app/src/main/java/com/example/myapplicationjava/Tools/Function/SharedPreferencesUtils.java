package com.example.myapplicationjava.Tools.Function;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SharedPreferencesUtils {

    private static final String PREF_NAME = "MyApplicationJava";
    private SharedPreferences sharedPreferences;
    private static Map<String, Boolean> keyChangeFlags = new HashMap<>();
    private static SharedPreferences.OnSharedPreferenceChangeListener sharedPreferenceChangeListener;

    public SharedPreferencesUtils(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // 保存字符串
    public void putString(String key, String value) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, value);
        editor.apply();
    }

    // 获取字符串
    public String getString(String key, String defaultValue) {
        return sharedPreferences.getString(key, defaultValue);
    }

    // 记录消息到SharedPreferences
    public void putStringJson(String jsonName,String message) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        // 从SharedPreferences中获取现有的记录列表
        String recordsJson = sharedPreferences.getString(jsonName, "[]");
        JSONArray recordsArray = new JSONArray();
        try {
            // 将现有的JSON字符串解析为JSONArray
            recordsArray = new JSONArray(recordsJson);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        // 创建一个新的JSONObject来存储当前的记录
        JSONObject newRecord = new JSONObject();
        try {
            newRecord.put("message", message);
            newRecord.put("timestamp", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
        } catch (JSONException e) {
            e.printStackTrace();
        }
        // 将新的记录添加到JSONArray中
        recordsArray.put(newRecord);
        // 将更新后的JSONArray转换为字符串并存储在SharedPreferences中
        editor.putString(jsonName, recordsArray.toString());
        editor.apply();
    }

    public List<JSONObject> getStringJson(String jsonName) {
        // 从SharedPreferences中获取现有的记录列表
        String recordsJson = sharedPreferences.getString(jsonName, "[]");
        JSONArray recordsArray = new JSONArray();
        try {
            // 将现有的JSON字符串解析为JSONArray
            recordsArray = new JSONArray(recordsJson);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        // 将JSONArray转换为JSONObject列表
        List<JSONObject> recordsList = new ArrayList<>();
        for (int i = 0; i < recordsArray.length(); i++) {
            try {
                recordsList.add(recordsArray.getJSONObject(i));
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return recordsList;
    }
    // 清除所有数据
    public void clear() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }

    // 删除指定键的数据
    public void remove(String key) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(key);
        editor.apply();
    }

    // 注册监听器
    public static void registerKeyChangeListener(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sharedPreferenceChangeListener = new SharedPreferences.OnSharedPreferenceChangeListener() {
            @Override
            public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
                keyChangeFlags.put(key, true);
            }
        };
        sharedPreferences.registerOnSharedPreferenceChangeListener(sharedPreferenceChangeListener);
    }

    // 检查特定 key 是否发生变化
    public static boolean hasKeyChanged(String key) {
        return keyChangeFlags.getOrDefault(key, false);
    }

    // 重置特定 key 的变化标志
    public static void resetKeyChangedFlag(String key) {
        keyChangeFlags.put(key, false);
    }

    // 注销监听器
    public static void unregisterKeyChangeListener(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sharedPreferences.unregisterOnSharedPreferenceChangeListener(sharedPreferenceChangeListener);
    }
}
