package com.swd.ljdw.user.entity.pojo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CarModifyExcelDto {
    private Integer xh;
    private String imei;
    private String simNO;
    private String carNO;
    private String machineName;
    private String agentRemark;
    private String driverName;

    public CarModifyExcelDto(Integer xh) {
        this.xh = xh;
    }
}
