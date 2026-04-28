package com.swd.ljdw.location.entity.dto.qimen;

import java.util.List;

public class ImeiTrailResp extends ApiCommonResp{

    /**
     * true:调⽤成功；false:调⽤失败
     */
    private Boolean success;
    /**
     * data中记录数
     */
    private Integer total;
    /**
     * 异常⽂案（失败时必填)
     */
    private String errMsg;
    /**
     * 轨迹列表
     */
    private List<ImeiTrail> data;

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public String getErrMsg() {
        return errMsg;
    }

    public void setErrMsg(String errMsg) {
        this.errMsg = errMsg;
    }

    public List<ImeiTrail> getData() {
        return data;
    }

    public void setData(List<ImeiTrail> data) {
        this.data = data;
    }
}
