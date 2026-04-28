package com.swd.ljdw.device.entity.dto.req;


import lombok.Data;

@Data
public class MachineTypeAlias {

    private String id;

    private Integer machineTypeId;

    private String alias;

    private Long entId;

    private String createTime;
}
