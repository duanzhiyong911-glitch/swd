package com.swd.ljdw.alarm.entity.dto.res;

import lombok.Data;

/**
 * @author LJY
 */
@Data
public class EventCenterExcelVo {
    private Integer serialNum;

    private String machineName;

    private Integer eventName;

    private Integer speed;

    private String pictureUrl;

    private String videoUrl;

    private String location;

    private String dateTime;
}
