package com.swd.ljdw.device.entity.dto;
/**
 *
 * @author: saiuna
 * @Date: 2020/12/29  9:42
 */
public class VoiceReq extends BaseReq {

    private Long carId;

    private String imei;

    private String requestId;


    public Long getCarId() {
        return carId;
    }

    public void setCarId(Long carId) {
        this.carId = carId;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public VoiceReq() {
    }

    public VoiceReq(String imei, Integer pageSize) {
        super();
        this.imei = imei;
        this.setPageSize(5);
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("VoiceReq{");
        sb.append("imei='").append(imei).append('\'');
        sb.append('}');
        return sb.toString();
    }
}
