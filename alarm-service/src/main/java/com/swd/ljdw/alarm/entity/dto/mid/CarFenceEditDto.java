package com.swd.ljdw.alarm.entity.dto.mid;

import com.swd.ljdw.alarm.entity.po.CarFence;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarFenceEditDto {
    private CarFence carFence;
    private Integer mapType;
    private String lang;
}
