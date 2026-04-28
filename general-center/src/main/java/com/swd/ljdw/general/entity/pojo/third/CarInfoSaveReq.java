package com.swd.ljdw.general.entity.pojo.third;

import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;

public class CarInfoSaveReq implements Serializable {

    @ApiModelProperty(value = "请求类型，0:域名带端口，1：域名不带端口，2：IP带端口，3：IP不带端口")

    private Integer reqType;
    @ApiModelProperty(value = "车辆信息dto列表")

    private List<CarInfoDto> list;

    public Integer getReqType() {
        return reqType;
    }

    public void setReqType(Integer reqType) {
        this.reqType = reqType;
    }

    public List<CarInfoDto> getList() {
        return list;
    }

    public void setList(List<CarInfoDto> list) {
        this.list = list;
    }
}
