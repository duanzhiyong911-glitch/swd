package com.swd.ljdw.api.pojo.device;

import lombok.Data;

import java.util.List;

@Data
public class RemoteGetCarsBySubFlagLimitDto {

    private Long entId;
    private Boolean isActive;
    private Integer offset;
    private Integer pageSize;

    private List<Integer> machineTypes;

    private Integer subFlag;
    private String parentLink;
}
