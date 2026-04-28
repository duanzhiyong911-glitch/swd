package com.swd.ljdw.api.pojo.alarm;

import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import lombok.*;

import java.util.List;

/**
 * @author lrk
 * @date 2025/5/22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class RemoteVideoMachineAlarmReq extends CommonBaseReq {

    private String userName;

    private Long carId;

    private String alarmId;

    private String carIdsJoin;

    private List<Long> carIds;

    private List<Integer> alarmTypes;

    private Boolean includeSub;

    private List<AlarmItem> alarmItems;

    private Integer handleType;

    private Integer handleResult;

    private String handleRemark;

    private List<Integer> handleStatusList;

    private Boolean isApp;

    private Integer mapType;

    private List<RemoteCarResDto> cars;

    private Long targetUserId;

    private List<Integer> riskLevels;

    @Data
    public static class AlarmItem {
        private String alarmId;
        private Long carId;
        private String handleTime;
    }

}
