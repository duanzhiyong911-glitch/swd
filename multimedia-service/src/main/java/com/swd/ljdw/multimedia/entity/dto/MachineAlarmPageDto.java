package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

import java.util.List;

@Data
public class MachineAlarmPageDto {

    private List<MachineAlarmDto> machineAlarmDtos;

    private Integer total;

}
