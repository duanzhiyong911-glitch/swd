package com.swd.ljdw.alarm.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author LSY
 * @since 2023/8/18
 */
@Data
public class AttachmentBatch {
    /**
     * 主键id
     */
    @ApiModelProperty(value = "主键", name = "id")
    private String id;
    /**
     * 车辆ID
     */
    @ApiModelProperty(value = "车辆Id")
    private Long carId;
    /**
     * imei
     */
    @ApiModelProperty(value = "imei")
    private String imei;
    /**
     * 设备名称
     */
    @ApiModelProperty(value = "设备名称")
    private String machineName;
    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;
    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 图片数量
     */
    @ApiModelProperty(value = "图片数量")
    private Integer imgSum;

    /**
     * 视频数量
     */
    @ApiModelProperty(value = "视频数量")
    private Integer videoSum;

}

