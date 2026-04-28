package com.swd.ljdw.device.entity.pojo.business;

import com.swd.ljdw.device.entity.dto.CarRenewOriginDto;

import java.util.List;

public class CarRenewDto {

    /**操作人*/
    private Long userId;

    /**操作人 类型*/
    private Integer userType;

    /**业务 其中receiver 作为car的userId 使用*/
    private List<CarRenewOriginDto> carRenews;

    public CarRenewDto() {
    }

    public CarRenewDto(Long userId, Integer userType) {
        this.userId = userId;
        this.userType = userType;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getUserType() {
        return userType;
    }

    public void setUserType(Integer userType) {
        this.userType = userType;
    }

    public List<CarRenewOriginDto> getCarRenews() {
        return carRenews;
    }

    public void setCarRenews(List<CarRenewOriginDto> carRenews) {
        this.carRenews = carRenews;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("CarRenewDto{");
        sb.append("userId=").append(userId);
        sb.append(", userType=").append(userType);
        sb.append(", carRenews=").append(carRenews);
        sb.append('}');
        return sb.toString();
    }
}
