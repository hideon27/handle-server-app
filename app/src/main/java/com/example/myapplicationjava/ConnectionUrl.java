package com.example.myapplicationjava;

public class ConnectionUrl {
    String ip ="10.0.2.2";//avd测试本地
    String ip2 ="118.178.138.167";//测试云服务器
    String ip3 ="127.0.0.1";//


    String ip4 = "8.154.36.121";//正式云服务器

    String port = "3000";
    public ConnectionUrl(){}
    public String  getUrl(){
        return "http://"+ip+":"+port;
    }
}
