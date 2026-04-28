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
public class RemoteVideoMachineAlarmPageDto {

    private Integer total;

    private List<RemoteVideoMachineAlarmDto> alarmDtos;

}
