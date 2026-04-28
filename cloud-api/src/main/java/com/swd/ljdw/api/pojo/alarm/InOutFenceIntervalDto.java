package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

/**
 * @author zcone
 */
@Data
public class InOutFenceIntervalDto {
    private Long fkId;
    private Integer fkIdType;
    private String startTime;
    private String endTime;
    private String carFenceIds;

}
