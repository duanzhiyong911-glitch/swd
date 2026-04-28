package com.swd.ljdw.api.pojo.alarm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author lrk
 * @date 2025/5/22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemoteEventHandleStatReq {

    private List<Long> carIds;

    private String startTime;

    private String endTime;

    private List<Integer> alarmTypes;

    private Boolean includeSub;

}
