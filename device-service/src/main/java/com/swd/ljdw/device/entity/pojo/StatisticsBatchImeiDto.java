package com.swd.ljdw.device.entity.pojo;

import lombok.Data;

import java.util.List;

/**
 * @author zcone
 */
@Data
public class StatisticsBatchImeiDto {

    private List<String> imeiList;
    private String statisticsTime;

}
