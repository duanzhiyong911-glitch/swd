package com.swd.ljdw.alarm.entity.dto.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author lrk
 * @date 2025/3/18
 */
@Data
public class EventCenterToastReq {

    @NotBlank
    private String startTime;

    @NotBlank
    private String endTime;

    private List<Integer> alarmTypes;

    private Boolean includeSub;

}
