package com.swd.ljdw.api.pojo.location.statistics;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteStopDetailDto {
    private Long carId;
    private String startTime;
    private String endTime;
    private Boolean acc;
    private Integer rowCount;
    private Integer pageNO;
    private Integer stopInterval;
    private Integer mapType;

}
