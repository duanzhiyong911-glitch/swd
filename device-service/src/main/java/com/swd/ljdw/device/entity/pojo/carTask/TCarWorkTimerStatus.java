package com.swd.ljdw.device.entity.pojo.carTask;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
* 
* @TableName tcarworktimerstatus
*/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TCarWorkTimerStatus implements Serializable {

    /**
    * 
    */
    @ApiModelProperty("主键id")
    private Long id;
    /**
    * 设备唯一标识
    */
    @ApiModelProperty("设备唯一标识")
    private String imei;
    /**
    * 断油电状态
    */
    @ApiModelProperty("断油电状态（0.未执行 1.已执行 -1.不涉及）")
    private Integer pOilStatus;

    @ApiModelProperty("任务类型（0.无任务 1.断油电）")
    private String workType;
}
