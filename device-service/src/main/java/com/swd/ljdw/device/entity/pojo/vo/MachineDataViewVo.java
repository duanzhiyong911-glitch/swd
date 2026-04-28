package com.swd.ljdw.device.entity.pojo.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Jaffer
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MachineDataViewVo {
    @ApiModelProperty(value = "已过期数量")
    private Integer expiredCount;
    @ApiModelProperty(value = "即将过期数量")
    private Integer expiringCount;
}
