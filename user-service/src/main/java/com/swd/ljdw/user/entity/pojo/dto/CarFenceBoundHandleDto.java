package com.swd.ljdw.user.entity.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarFenceBoundHandleDto {
    private Long carId ;
    private List<Long> carFenceIds ;
    private String lang ;

    public CarFenceBoundHandleDto(Long carId, List<Long> carFenceIds) {
        this.carId = carId;
        this.carFenceIds = carFenceIds;
    }
}
