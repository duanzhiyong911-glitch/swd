package com.swd.ljdw.user.entity.pojo.query;

import com.swd.ljdw.commons.pojo.CommonBaseReq;

/**
 *  轨迹计算-归档
 *
 * @author saiuna
 * @date 2021-01-11 11:08:09
 */
public class PositionArchiveReq extends CommonBaseReq {

    private String imei;

    private Long carId;

    public String getimei() {
        return imei;
    }

    public void setimei(String imei) {
        this.imei = imei;
    }

    public Long getcarId() {
        return carId;
    }

    public void setcarId(Long carId) {
        this.carId = carId;
    }

}
