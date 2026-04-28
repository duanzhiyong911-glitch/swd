package com.swd.ljdw.location.entity.dto.third;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class GroupCarDto {
    /** 停留 */
    private Integer stops;
    /**超速*/
    private Integer speeds;
    /**里程*/
    private Integer mileage;

    private String createTime;

    public GroupCarDto(Integer stops, Integer speeds, Integer mileage) {
        this.stops = stops;
        this.speeds = speeds;
        this.mileage = mileage;
    }

    /**
     * @return stops = speeds = mileage = 0
     * @author: saiuna
     * @Date: 2021/1/15  15:00
     */
    public GroupCarDto(String createTime) {
        this.stops = 0;
        this.speeds = 0;
        this.mileage = 0;
        this.createTime = createTime;
    }

}
