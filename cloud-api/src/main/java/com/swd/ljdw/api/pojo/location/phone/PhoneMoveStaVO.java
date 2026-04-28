package com.swd.ljdw.api.pojo.location.phone;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 移动统计
 *
 * @author icxx
 * @version 1.4.0
 * @since 2023 -06-16 14:03:05
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PhoneMoveStaVO {

    @ApiModelProperty(value = "总里程")
    private Long totalMileage;

    @ApiModelProperty(value = "每天里程，根据传入的UTC时间，+24小时一条记录")
    private List<PhoneDayMileage> list;

}
