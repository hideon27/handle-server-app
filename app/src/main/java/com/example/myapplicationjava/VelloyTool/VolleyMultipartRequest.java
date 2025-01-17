package com.example.myapplicationjava.VelloyTool;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.HttpHeaderParser;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class VolleyMultipartRequest extends Request<NetworkResponse> {
    private static final String TWO_HYPHENS = "--";
    private static final String LINE_END = "\r\n";
    private static final String BOUNDARY = "VolleyBoundary" + System.currentTimeMillis();
    private static final int MY_SOCKET_TIMEOUT_MS = 400000; //400秒延迟

    private final Response.Listener<NetworkResponse> mListener;
    private final byte[] mImageData;
    private String imageId;

    public VolleyMultipartRequest(String url, byte[] imageData, String imageId,  Response.Listener<NetworkResponse> listener, Response.ErrorListener errorListener) {
        super(Method.POST, url, errorListener);
        this.mListener = listener;
        this.mImageData = imageData;
        this.imageId = imageId;
    }

    @Override
    public String getBodyContentType() {
        return "multipart/form-data;boundary=" + BOUNDARY;
    }

    @Override
    public byte[] getBody() throws AuthFailureError {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);

        try {
            // 添加 imageId 字段
            dos.writeBytes(TWO_HYPHENS + BOUNDARY + LINE_END);
            dos.writeBytes("Content-Disposition: form-data; name=\"image_id\"" + LINE_END);
            dos.writeBytes(LINE_END);
            dos.writeBytes(imageId + LINE_END);

            // 添加图片文件字段
            dos.writeBytes(TWO_HYPHENS + BOUNDARY + LINE_END);
            dos.writeBytes("Content-Disposition: form-data; name=\"picture\"; filename=\"" + imageId + ".jpg\"" + LINE_END);
            dos.writeBytes("Content-Type: image/jpeg" + LINE_END);
            dos.writeBytes(LINE_END);
            dos.write(mImageData);
            dos.writeBytes(LINE_END);

            // 结束标记
            dos.writeBytes(TWO_HYPHENS + BOUNDARY + TWO_HYPHENS + LINE_END);
            dos.flush();
            return bos.toByteArray();
        } catch (IOException e) {
            throw new AuthFailureError("Failed to encode multipart data", e);
        }
    }


    @Override
    public RetryPolicy getRetryPolicy() {
        return new DefaultRetryPolicy(
                MY_SOCKET_TIMEOUT_MS,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        );
    }

    @Override
    protected Response<NetworkResponse> parseNetworkResponse(NetworkResponse response) {
        return Response.success(response, HttpHeaderParser.parseCacheHeaders(response));
    }

    @Override
    protected void deliverResponse(NetworkResponse response) {
        mListener.onResponse(response);
    }
}

