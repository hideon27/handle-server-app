package com.example.myapplicationjava.Tools;

public class ConnectionUrl {
    String ip ="10.0.2.2";//avd测试本地
    String ip2 ="118.178.138.167";//测试云服务器
    String ip3 ="127.0.0.1";//


    String ip4 = "110.40.170.232";//正式云服务器

    String ip5 = "http://1nd0165zd5753.vicp.fun";//内网穿透服务器

    String port = "3000";
    public ConnectionUrl(){}
    public String  getUrl(){
        return "http://"+ip+":"+port;
    }
//    public String  getUrl(){
//        return ip5;
//    }
}
