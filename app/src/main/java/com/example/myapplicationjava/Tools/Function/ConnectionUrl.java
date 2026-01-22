package com.example.myapplicationjava.Tools.Function;

import java.net.MalformedURLException;
import java.net.URL;

public class ConnectionUrl {
    // 使用常量定义IP地址和端口
    private static final String IP_AVD = "10.0.2.2"; // AVD测试本地
    private static final String IP_CLOUD_TEST = "118.178.138.167"; // 测试云服务器
    private static final String IP_LOCALHOST = "127.0.0.1"; // 本地
    private static final String IP_CLOUD_PROD = "110.40.170.232"; // 正式云服务器
    //private static final String URL_INNER_NET = "http://1nd0165zd5753.vicp.fun"; // 内网穿透服务器
    private static final String URL_INNER_NET = "http://ex106597nl620.vicp.fun";
    private static final String test = "http://103228282ibgn.vicp.fun";
    private static final String PORT = "3000";

    public ConnectionUrl() {}

    /**
     * 获取连接URL
     * @return 返回有效的URL字符串
     * @throws IllegalArgumentException 如果URL无效
     */
    public String getUrl() {
        String url = URL_INNER_NET;
        //String url = "http://" + IP_AVD + ":" + PORT;
        try {
            new URL(url); // 检查URL是否有效
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid URL: " + url, e);
        }
        return url;
    }
}
