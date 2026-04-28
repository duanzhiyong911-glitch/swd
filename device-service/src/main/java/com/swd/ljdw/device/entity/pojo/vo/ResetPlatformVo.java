package com.swd.ljdw.device.entity.pojo.vo;

import io.swagger.annotations.ApiModelProperty;

import java.util.List;

public class ResetPlatformVo {

    @ApiModelProperty(value = "设备IMEI列表")
    private List<String> imeis;

    @ApiModelProperty(value = "平台时间")
    private String platformTime;

    @ApiModelProperty(value = "年份")
    private Integer year;


    public List<String> getImeis() {
        return imeis;
    }

    public void setImeis(List<String> imeis) {
        this.imeis = imeis;
    }

    public String getPlatformTime() {
        return platformTime;
    }

    public void setPlatformTime(String platformTime) {
        this.platformTime = platformTime;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("ResetPlatformVo{");
        sb.append("imeis=").append(imeis);
        sb.append(", platformTime='").append(platformTime).append('\'');
        sb.append(", year='").append(year).append('\'');
        sb.append('}');
        return sb.toString();
    }
}
