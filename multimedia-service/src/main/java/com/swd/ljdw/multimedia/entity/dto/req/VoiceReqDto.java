package com.swd.ljdw.multimedia.entity.dto.req;

import lombok.Data;

/**
 *
 * @author: saiuna
 * @Date: 2020/12/29  9:42
 */
@Data
public class VoiceReqDto extends BaseReq {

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

    public VoiceReqDto() {
    }

    public VoiceReqDto(String imei, Integer pageSize) {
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
