package com.swd.ljdw.general.entity.pojo.media;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LJY
 */
@Data
public class MachineAlarmVo extends MachineAlarmPo {
    /**校验经度*/
    @ApiModelProperty(value = "校验经度")
    private Double lonc;
    /**校验纬度*/
    @ApiModelProperty(value = "校验纬度")
    private Double latc;
    /**
     * 附件批次
     */
    @ApiModelProperty(value = "附件批次")
    private AttachmentBatchVo attachmentBatch;

    /**
     * 设备名称
     */
    private String machineName;
}
