package com.swd.ljdw.function.pack.entity.pojo.instruction;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-断油电指令返参
 * @Author ZCone
 * @Since 2022/11/19 17:25
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientPoilStatusVo {

    @ApiModelProperty(value = "断油电状态：1.是 0.否")
    private Integer poilStatus;
}
