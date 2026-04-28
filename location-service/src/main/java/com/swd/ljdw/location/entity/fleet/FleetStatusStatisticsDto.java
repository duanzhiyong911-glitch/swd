package com.swd.ljdw.location.entity.fleet;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FleetStatusStatisticsDto {
    private List<Integer> types;
    private String startTime;
    private String endTime;
}
