package com.swd.ljdw.user.entity.pojo.vo;

/**
 *
 * @author: saiuna
 * @Date: 2020/11/18  19:18
 */
public class UserCarVo {

    /** 车辆id */
    private Long carId;

    /** 用户id */
    private Long userId;

    private String imei;

    /**
     * 用户类型
     */
    private Integer userType;

    /** 设备名称 */
    private String machineName;

    /**
     * 指令流水号
     */
    private String serNO;

    /**录音类型 0 手动录音， 1: 开启自动录音，  2： 关闭自动录音 */
    private Integer voiceType;


    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public Long getCarId() {
        return carId;
    }

    public void setCarId(Long carId) {
        this.carId = carId;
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

    public String getMachineName() {
        return machineName;
    }

    public void setMachineName(String machineName) {
        this.machineName = machineName;
    }

    public String getSerNO() {
        return serNO;
    }

    public void setSerNO(String serNO) {
        this.serNO = serNO;
    }

    public Integer getVoiceType() {
        return voiceType;
    }

    public void setVoiceType(Integer voiceType) {
        this.voiceType = voiceType;
    }
}
