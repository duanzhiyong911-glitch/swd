package com.swd.ljdw.device.entity.dto;


import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;

public class OnlineArchiveReq extends CommonBaseReq {

    @ApiModelProperty(value = "当前时间")
    private String nowDate;

    public String getNowDate() {
        return nowDate;
    }

    public void setNowDate(String nowDate) {
        this.nowDate = nowDate;
    }
}
