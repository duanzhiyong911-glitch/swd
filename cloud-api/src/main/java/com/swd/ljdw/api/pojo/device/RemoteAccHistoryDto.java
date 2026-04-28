package com.swd.ljdw.api.pojo.device;

import lombok.Data;

/**
 * @author zcone
 */
@Data
public class RemoteAccHistoryDto {

    private Long carId;

    private Integer accState;

    private String startTime;

    private String endTime;

    private Integer rowCount;

    private Integer pageNO;

}
