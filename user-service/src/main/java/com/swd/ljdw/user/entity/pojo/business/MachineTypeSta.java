package com.swd.ljdw.user.entity.pojo.business;

import lombok.*;

@Data
@ToString
@Builder
public class MachineTypeSta {
    private Integer machineType;
    private String machineTypeName;
    private Integer scount;
    private double percent;

}
