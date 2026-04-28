package com.swd.ljdw.general.entity.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description 历史导出任务关联设备日志VO
 * @Author ZCone
 * @Since 2023/7/5 10:44
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("历史导出任务关联设备日志VO")
public class ExportTaskCarLogVO {

    @ApiModelProperty(value = "导出任务关联设备日志id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "历史导出任务id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long taskTriggerLogId;

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "oss对象名称")
    private String ossObjectName;

    @ApiModelProperty(value = "oss文件链接")
    private String ossUrl;

    @ApiModelProperty(value = "创建时间（UTC）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty(value = "更新时间（UTC）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

}
