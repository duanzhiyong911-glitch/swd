package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;

/**
 * 过期设备查询参数
 * @author: saiuna
 * @Date: 2020/11/20  10:50
 */
public class CarExpireReq extends BaseReq {

    /**
     * true 已过期， false, 即将到期
     * @author: saiuna
     * @Date: 2020/11/20  10:54
     */
    @ApiModelProperty(value = "是否过期")
    private Boolean expired;

    public Boolean getExpired() {
        return expired;
    }

    public void setExpired(Boolean expired) {
        this.expired = expired;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("CarExpireReq{");
        sb.append(", expired=").append(expired);
        sb.append('}');
        return sb.toString();
    }
}
