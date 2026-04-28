package com.swd.ljdw.device.entity.pojo.rollCall;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("定位监控-点名分组dto")
public class RollCallGroupDto {
    
    @ApiModelProperty("组织ID")
    private Long entId;

}
