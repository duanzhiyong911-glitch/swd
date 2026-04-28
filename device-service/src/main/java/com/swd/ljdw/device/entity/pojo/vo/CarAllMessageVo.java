package com.swd.ljdw.device.entity.pojo.vo;

public class CarAllMessageVo {

    Long targetUserId;
    Integer groupId;
    Integer mapType;
    Integer orderType;
    Boolean statusFlag;

    public CarAllMessageVo(Long targetUserId, Integer groupId, Integer mapType, Integer orderType, Boolean statusFlag) {
        this.targetUserId = targetUserId;
        this.groupId = groupId;
        this.mapType = mapType;
        this.orderType = orderType;
        this.statusFlag = statusFlag;
    }

    public CarAllMessageVo() {
    }

    public Long getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(Long targetUserId) {
        this.targetUserId = targetUserId;
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public Integer getMapType() {
        return mapType;
    }

    public void setMapType(Integer mapType) {
        this.mapType = mapType;
    }

    public Integer getOrderType() {
        return orderType;
    }

    public void setOrderType(Integer orderType) {
        this.orderType = orderType;
    }

    public Boolean getStatusFlag() {
        return statusFlag;
    }

    public void setStatusFlag(Boolean statusFlag) {
        this.statusFlag = statusFlag;
    }
}
