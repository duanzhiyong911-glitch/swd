package com.swd.ljdw.general.entity.pojo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddressVO {
    private Double lon;
    private Double lat;

    public AddressVO() {
    }

    public AddressVO(Double lon, Double lat) {
        this.lon = lon;
        this.lat = lat;
    }
}
