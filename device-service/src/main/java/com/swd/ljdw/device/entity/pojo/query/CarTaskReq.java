package com.swd.ljdw.device.entity.pojo.query;

import io.swagger.annotations.ApiModelProperty;

/**
 * 数据导出
 */
public class CarTaskReq {

    @ApiModelProperty(value = "车辆ID")
    private Long carId;

    @ApiModelProperty(value = "目标用户ID")
    private Long targetUserId;

    @ApiModelProperty(value = "是否包含下级")
    private Boolean subFlage;

    @ApiModelProperty(value = "是否激活")
    private Boolean active;

    @ApiModelProperty(value = "导出字段类型，true: 全选（默认），other：自定义")
    private Boolean allFlage;

    @ApiModelProperty(value = "基础参数，将所需的字段（数字）以逗号隔开，作为额外需要获取的")
    private String baseParams;

    @ApiModelProperty(value = "状态参数")
    private String stateParams;


    public Long getCarId() {
        return carId;
    }

    public void setCarId(Long carId) {
        this.carId = carId;
    }

    public Long getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(Long targetUserId) {
        this.targetUserId = targetUserId;
    }

    public Boolean getSubFlage() {
        return subFlage == null ? Boolean.FALSE : subFlage;
    }

    public void setSubFlage(Boolean subFlage) {
        this.subFlage = subFlage;
    }

    public Boolean getActive() {
        return active == null ? Boolean.TRUE : active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Boolean getAllFlage() {
        return allFlage;
    }

    public void setAllFlage(Boolean allFlage) {
        this.allFlage = allFlage;
    }

    public String getBaseParams() {
        return baseParams;
    }

    public void setBaseParams(String baseParams) {
        this.baseParams = baseParams;
    }

    public String getStateParams() {
        return stateParams;
    }

    public void setStateParams(String stateParams) {
        this.stateParams = stateParams;
    }
}
