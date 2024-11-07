package com.example.myapplicationjava.tools;

public class ImageInfo {    //图片信息的javabean

    private String pictureName;;
    private String sidName;
    private int start;
    private int end;

    public ImageInfo(String pictureName, String sidName, int start, int end) {
        this.pictureName = pictureName;
        this.sidName = sidName;
        this.start = start;
        this.end = end;
    }

    public void setPictureName(String pictureName) {
        this.pictureName = pictureName;
    }

    public void setSidName(String sidName) {
        this.sidName = sidName;
    }

    public void setStart(int start) {
        this.start = start;
    }

    public void setEnd(int end) {
        this.end = end;
    }

    public int getEnd() {
        return end;
    }

    public int getStart() {
        return start;
    }

    public String getPictureName() {
        return pictureName;
    }

    public String getSidName() {
        return sidName;
    }
}
