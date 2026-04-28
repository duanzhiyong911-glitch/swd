package com.swd.ljdw.location.entity.dto.qimen;


import io.swagger.annotations.ApiModelProperty;

public class ImeiTrailReq extends ApiCommonReq {


    @ApiModelProperty(value = "IMEI列表")
    private String imeis;
    @ApiModelProperty(value = "开始时间")
    private String start_time;
    @ApiModelProperty(value = "结束时间")
    private String end_time;



    public String getImeis() {
        return imeis;
    }

    public void setImeis(String imeis) {
        this.imeis = imeis;
    }

    public String getStart_time() {
        return start_time;
    }

    public void setStart_time(String start_time) {
        this.start_time = start_time;
    }

    public String getEnd_time() {
        return end_time;
    }

    public void setEnd_time(String end_time) {
        this.end_time = end_time;
    }
}
