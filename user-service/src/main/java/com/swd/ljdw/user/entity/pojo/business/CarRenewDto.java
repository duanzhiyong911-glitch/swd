package com.swd.ljdw.user.entity.pojo.business;

import com.swd.ljdw.user.entity.pojo.CarRenew;

import java.util.List;

public class CarRenewDto {

    /**操作人*/
    private Long userId;

    /**操作人 类型*/
    private Integer userType;

    /**业务 其中receiver 作为car的userId 使用*/
    private List<CarRenew> carRenews;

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

    public List<CarRenew> getCarRenews() {
        return carRenews;
    }

    public void setCarRenews(List<CarRenew> carRenews) {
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
