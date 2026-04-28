package com.swd.ljdw.device.entity.pojo.business;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class MachineTypeSta {
    private Integer machineType;
    private Integer scount;
    private double percent;

    public MachineTypeSta() {
    }


    public MachineTypeSta(Integer machineType, Integer scount) {
        this.machineType = machineType;
        this.scount = scount;
    }

    public MachineTypeSta(Integer machineType, Integer scount, double percent) {
        this.machineType = machineType;
        this.scount = scount;
        this.percent = percent;
    }
}
