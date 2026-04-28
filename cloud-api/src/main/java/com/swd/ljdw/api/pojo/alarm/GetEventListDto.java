package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/18
 */
@Data
public class GetEventListDto {
    private String carIds;

    private List<Long> carIdList;
    private String alarmType;

    private List<Integer> alarmTypeList;
    private String startTime;
    private String endTime;
    private List<Long> versionIds;
    private Boolean subFlag;
    private String parentLink;
    private Long entId;
    private String utcZero;
}
