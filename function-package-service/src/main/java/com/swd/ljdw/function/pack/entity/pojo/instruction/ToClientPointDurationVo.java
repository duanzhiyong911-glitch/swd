package com.swd.ljdw.function.pack.entity.pojo.instruction;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-指令定位间隔返参
 * @Author ZCone
 * @Since 2022/11/19 17:22
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientPointDurationVo {

    @ApiModelProperty(value = "最小定位时间，单位：s")
    private Integer minPointTime;
}
