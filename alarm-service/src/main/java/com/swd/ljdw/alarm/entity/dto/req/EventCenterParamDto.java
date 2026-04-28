package com.swd.ljdw.alarm.entity.dto.req;

import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import lombok.Data;

import java.util.List;

/**
 * @author lrk
 * @date 2025/5/19
 */
@Data
public class EventCenterParamDto extends CommonBaseReq {

    private Long carId;

    private List<Integer> handleStatusList;

    private String alarmId;

    private Boolean includeSub;

    private List<Long> entIds;

    private List<Long> carIds;

    private Boolean needImage;

    private Integer mapType;

    private List<RemoteCarResDto> cars;

    private List<Integer> alarmTypes;

    private Long targetUserId;

    private List<Integer> riskLevels;

}
