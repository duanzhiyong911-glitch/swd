package com.swd.ljdw.location.entity.po;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaiDuPosition {
    private Long id;

    private String imeiStartEndTime;

    private Integer mileage;

    private String startTime;

    private String updateTime;
}
