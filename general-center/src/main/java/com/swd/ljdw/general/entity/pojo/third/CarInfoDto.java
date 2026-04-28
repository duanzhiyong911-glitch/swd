package com.swd.ljdw.general.entity.pojo.third;

import io.swagger.annotations.ApiModelProperty;

public class CarInfoDto extends CarInfo {
    /**
     * imei
     */
    @ApiModelProperty(value = "imei")
    private String imei;

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }
}
