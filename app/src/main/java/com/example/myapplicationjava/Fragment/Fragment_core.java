package com.example.myapplicationjava.Fragment;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.myapplicationjava.Tools.Function.AlertDialogUtil;
import com.example.myapplicationjava.Tools.Function.ConnectionUrl;
import com.example.myapplicationjava.R;
import com.example.myapplicationjava.User.UserQueryCoresResults;
import com.example.myapplicationjava.Tools.Function.JsonResponseHandler;
import com.example.myapplicationjava.Tools.MyApplication;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.style.StyleSpan;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


public class Fragment_core extends Fragment {

    private View root;

    private int checkedItem = 0; // 岩芯默认选中的item
    private EditText sidEditText, startEditText, endEditText, depthEditText, typeEditText,stratumEditText,uploaderNumEditText,coreIdEditText;

    public Fragment_core() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        if (root == null) {
            root = inflater.inflate(R.layout.user_fragment_core, container, false);
        }


        TextView selectText = root.findViewById(R.id.selectText);
        String text = selectText.getText().toString();
        SpannableString spannableString = new SpannableString(text);
        int startIndex = text.indexOf("岩芯");
        int endIndex = startIndex + "岩芯".length();
        // 设置加粗样式，Typeface.BOLD 表示加粗
        StyleSpan boldSpan = new StyleSpan(Typeface.BOLD);
        spannableString.setSpan(boldSpan, startIndex, endIndex, SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE);
        selectText.setText(spannableString);

        coreIdEditText = root.findViewById(R.id.coreIdEditText);
        sidEditText = root.findViewById(R.id.SidEditText);
        startEditText = root.findViewById(R.id.StartEditText);
        endEditText = root.findViewById(R.id.EndEditText);
        depthEditText = root.findViewById(R.id.DepthEditText);
        typeEditText = root.findViewById(R.id.TypeEditText);
        stratumEditText = root.findViewById(R.id.StratumEditText);
        uploaderNumEditText = root.findViewById(R.id.UploaderNumEditText);

        Button select = root.findViewById(R.id.select);
        select.setOnClickListener(v -> selectRun());
        Button coreSearchStratum = root.findViewById(R.id.CoreSearchStratum);
        coreSearchStratum.setOnClickListener(v ->getStratumName());
        return root;

    }

    private double getDouble(String s) {
        if (s.isEmpty()) {
            return -1.0;
        }
        return Double.parseDouble(s);
    }

    private void selectRun() {

        String imageId = coreIdEditText.getText().toString().trim();
        String imageName = sidEditText.getText().toString().trim();
        double segStart = getDouble(startEditText.getText().toString().trim());
        double segEnd = getDouble(endEditText.getText().toString().trim());
        double segLen = getDouble(depthEditText.getText().toString().trim());
        String segType = typeEditText.getText().toString().trim();
        String stratumId = stratumEditText.getText().toString().trim();
        String uploaderNum = uploaderNumEditText.getText().toString().trim();

        Intent intent = new Intent(requireActivity(), UserQueryCoresResults.class);
        intent.putExtra("imageId", imageId);
        intent.putExtra("imageName", imageName);
        intent.putExtra("segStart", segStart);
        intent.putExtra("segEnd", segEnd);
        intent.putExtra("segLen", segLen);
        intent.putExtra("segType", segType);
        intent.putExtra("stratumId", stratumId);
        intent.putExtra("uploaderNum", uploaderNum);
        startActivity(intent);

    }


    private void getStratumName() {
        //String url = "http://118.178.138.167:3000/getStratumName";
        String url = new ConnectionUrl().getUrl()+"/getStratumName";
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null , response -> {
            JsonResponseHandler.ApiResponse apiResponse = JsonResponseHandler.parseResponse(response);
            if (apiResponse.isSuccess()) {
                try {
                    JSONArray jsonArray = apiResponse.getData().getJSONArray("result");
                    String[] StratumNames = new String[jsonArray.length()];
                    String[] StratumId = new String[jsonArray.length()];
                    String[] StratumLen = new String[jsonArray.length()];
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        StratumNames[i] = jsonObject.getString("stratumName");
                        StratumId[i] = jsonObject.getString("stratumId");
                        StratumLen[i] = jsonObject.getString("stratumLen");
                    }

                    showRadioButtonSearchDialog(StratumNames, StratumId,stratumEditText);
                    //showRadioButtonDialog(StratumNames, StratumId, StratumLen);

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            else {
                Log.e("Error", "Error message: " + apiResponse.getErrorMessage());
                Toast.makeText(getActivity(), apiResponse.getErrorMessage(), Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            Log.e("HTTP Error", error.toString());
            Toast.makeText(getActivity(), error.toString(), Toast.LENGTH_SHORT).show();
        });
        MyApplication.getInstance().getRequestQueue().add(jsonObjectRequest);
    }



    private void showRadioButtonSearchDialog(String [] SelectNames, String[] SelectId,EditText editText) {
        // 在你的Activity或Fragment中调用
        AlertDialogUtil.showGenericSearchableSelectionDialog(
                getActivity(),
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

    private void showRadioButtonDialog(String[] StratumNames, String[] StratumId, String[] StratumLen) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("选择所属岩柱")
                .setSingleChoiceItems(StratumNames, checkedItem, (dialog, which) -> checkedItem = which)
                .setPositiveButton("确定", (dialog, which) -> {
                    if (StratumNames.length > 0) {
                        stratumEditText.setText(StratumId[checkedItem]);
                    }
                })
                .setNegativeButton("取消", null);
        AlertDialog dialog = builder.create();
        dialog.show();
    }

}