package com.swd.ljdw.general.entity.pojo.third;

import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

public class CarInfoPushReq implements Serializable {

    @ApiModelProperty(value = "需推送车辆信息的用户ID")
    private Long userId;

    @ApiModelProperty(value = "车辆分类，1：头车 2：尾车")
    private String carType;

    @ApiModelProperty(value = "运送业者公司名称")
    private String company;

    @ApiModelProperty(value = "运送业者统一编号")
    private String taxId;


    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getCarType() {
        return carType;
    }

    public void setCarType(String carType) {
        this.carType = carType;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getTaxId() {
        return taxId;
    }

    public void setTaxId(String taxId) {
        this.taxId = taxId;
    }
}
