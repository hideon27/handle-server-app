package com.example.myapplicationjava.tools;

public class UserInfo {    //图片信息的javabean

    private String account;
    private String num;
    private String name;
    private String sex;
    private String tel;
    public UserInfo(String account, String num, String name, String sex, String tel) {
        this.account = account;
        this.num = num;
        this.name = name;
        this.sex = sex;
        this.tel = tel;
    }

    public void setAccount(String account) {
        this.account = account;
    }
    public void setNum(String num) {
        this.num = num;
    }

    public void setName(String name) {
        this.name = name;
    }
    public void setSex(String sex) {
        this.sex = sex;
    }
    public void setTel(String tel) {
        this.tel = tel;
    }
    public String getAccount() {
        return account;
    }
    public String getNum() {
        return num;
    }
    public String getName() {
        return name;
    }
    public String getSex() {
        return sex;
    }
    public String getTel() {
        return tel;
    }
}
