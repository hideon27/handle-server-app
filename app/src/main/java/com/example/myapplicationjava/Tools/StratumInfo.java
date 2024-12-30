package com.example.myapplicationjava.Tools;

public class StratumInfo {
    private String stratumId,stratumName,stratumAdd,stratumPro,stratumIntegrity,createTime;

    private Double stratumLen;

    public StratumInfo(String stratumId, String stratumName, Double stratumLen, String stratumAdd, String stratumPro, String stratumIntegrity, String createTime) {
        this.stratumId = stratumId;
        this.stratumName = stratumName;
        this.stratumLen = stratumLen;
        this.stratumAdd = stratumAdd;
        this.stratumPro = stratumPro;
        this.stratumIntegrity = stratumIntegrity;
        this.createTime = createTime;
    }

    public String getStratumId() {
        return stratumId;
    }

    public String getStratumName() {
        return stratumName;
    }

    public Double getStratumLen() {
        return stratumLen;
    }

    public String getStratumAdd() {
        return stratumAdd;
    }

    public String getStratumPro() {
        return stratumPro;
    }

    public String getStratumIntegrity() {
        return stratumIntegrity;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setStratumId(String stratumId) {
        this.stratumId = stratumId;
    }

    public void setStratumName(String stratumName) {
        this.stratumName = stratumName;
    }

    public void setStratumLen(Double stratumLen) {
        this.stratumLen = stratumLen;
    }

    public void setStratumAdd(String stratumAdd) {
        this.stratumAdd = stratumAdd;
    }

    public void setStratumPro(String stratumPro) {
        this.stratumPro = stratumPro;
    }

    public void setStratumIntegrity(String stratumIntegrity) {
        this.stratumIntegrity = stratumIntegrity;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }
}
