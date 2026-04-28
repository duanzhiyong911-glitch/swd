package com.swd.ljdw.api.pojo.location.phone;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 好友每天的里程
 *
 * @author icxx
 * @version 1.4.0
 * @since 2023 -06-16 14:03:05
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PhoneDayMileage {

    @ApiModelProperty(value = "开始时间，格式yyyy-MM-dd HH:mm:ss")
    private String startTime;

    @ApiModelProperty(value = "结束时间，格式yyyy-MM-dd HH:mm:ss")
    private String endTime;

    @ApiModelProperty(value = "当天里程(米)")
    private Long mileage;

}
