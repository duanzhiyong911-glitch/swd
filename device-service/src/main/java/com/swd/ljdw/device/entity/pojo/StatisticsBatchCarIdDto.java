package com.swd.ljdw.device.entity.pojo;

import lombok.Data;

import java.util.List;

/**
 * @author zcone
 */
@Data
public class StatisticsBatchCarIdDto {

    private List<Long> carIds;
    private String statisticsTime;

}
