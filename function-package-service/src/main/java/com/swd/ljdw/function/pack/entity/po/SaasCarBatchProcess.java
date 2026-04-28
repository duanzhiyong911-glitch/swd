package com.swd.ljdw.function.pack.entity.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "saas-设备批次进程")
public class SaasCarBatchProcess {

    @ApiModelProperty(value = "主键id")
    private Long id;

    @ApiModelProperty(value = "车辆批次id")
    private Long carBatchId;

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "设备名称")
    private String machineName;

    // 在导入、续订、升级操作中，只有导入才有可能会带iccid进来
    // 在使用时需考虑入参是否有带
    @ApiModelProperty(value = "iccid")
    private String iccid;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

}