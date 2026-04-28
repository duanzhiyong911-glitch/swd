package com.swd.ljdw.multimedia.entity.dto;

import com.swd.ljdw.multimedia.entity.po.MachineAlarmPo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LJY
 */
@Data
public class MachineAlarmDto extends MachineAlarmPo {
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
    private AttachmentBatchDto attachmentBatch;

    /**
     * 设备名称
     */
    private String machineName;
}
