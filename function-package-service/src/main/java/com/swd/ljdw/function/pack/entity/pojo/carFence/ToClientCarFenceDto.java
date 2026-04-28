package com.swd.ljdw.function.pack.entity.pojo.carFence;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/23 16:16
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientCarFenceDto {

    @ApiModelProperty(value = "围栏ids,多个都好分隔", required = true)
    private String carFenceIds;
}
