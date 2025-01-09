package com.example.myapplicationjava.Tools;

public class ImageInfo {    //图片信息的javabean

    private String imageId;
    private String pictureName;;
    private String sidName;
    private double start;
    private double end;

    public ImageInfo(String imageId,String pictureName, String sidName, double start, double end) {
        this.imageId = imageId;
        this.pictureName = pictureName;
        this.sidName = sidName;
        this.start = start;
        this.end = end;
    }


    public void setImageId(String imageId) {
        this.imageId = imageId;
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

    public double getEnd() {
        return end;
    }

    public double getStart() {
        return start;
    }

    public String getPictureName() {
        return pictureName;
    }

    public String getSidName() {
        return sidName;
    }
    public String getImageId() {
        return imageId;
    }
}
