package com.swd.ljdw.function.pack.entity.dto.mid;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MachineTypeStaDto {

    private Integer machineType;
    private Integer scount;
    private double percent;

    public MachineTypeStaDto(Integer machineType, Integer scount) {
        this.machineType = machineType;
        this.scount = scount;
    }

}
