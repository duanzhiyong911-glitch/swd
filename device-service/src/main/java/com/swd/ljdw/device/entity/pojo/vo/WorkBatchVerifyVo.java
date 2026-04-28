package com.swd.ljdw.device.entity.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkBatchVerifyVo {

    private String equipmentName;

    private String imei;

    private String userName;
}
