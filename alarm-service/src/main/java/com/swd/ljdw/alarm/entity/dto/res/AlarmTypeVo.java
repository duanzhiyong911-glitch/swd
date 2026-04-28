package com.swd.ljdw.alarm.entity.dto.res;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author lrk
 * @date 2025/3/21
 */
@Data
@Builder
public class AlarmTypeVo {

    private String name;

    private List<Integer> alarmTypes;

    private List<String> alarmTypeNames;

}
