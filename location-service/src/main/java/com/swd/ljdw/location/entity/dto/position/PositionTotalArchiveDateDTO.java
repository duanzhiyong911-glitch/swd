package com.swd.ljdw.location.entity.dto.position;

import lombok.Data;

/**
 * @author xJh
 * @date 2025/4/14
 * @description: 里程归档DTO
 **/
@Data
public class PositionTotalArchiveDateDTO {

    //统计的日期 yyyy-MM-dd
    private String date;

    //总里程
    private Integer totalMileage;
}
