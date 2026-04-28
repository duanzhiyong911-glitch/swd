package com.swd.ljdw.general.entity.pojo;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description 导出任务关联设备日志
 * @Author ZCone
 * @Since 2023/7/1 15:37
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("导出任务关联设备日志表")
@TableName("export_task_car_log")
public class ExportTaskCarLog {

    @ApiModelProperty(value = "导出任务关联设备日志id")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "导出任务id")
    @TableField("taskTriggerLogId")
    private Long taskTriggerLogId;

    @ApiModelProperty(value = "车辆id")
    @TableField("carId")
    private Long carId;

    @ApiModelProperty(value = "imei号")
    @TableField("imei")
    private String imei;

    @ApiModelProperty(value = "设备名称")
    @TableField("machineName")
    private String machineName;

    @ApiModelProperty(value = "oss对象名称")
    @TableField("ossObjectName")
    private String ossObjectName;

    @ApiModelProperty(value = "oss文件链接")
    @TableField("ossUrl")
    private String ossUrl;

    @ApiModelProperty(value = "创建时间（UTC）")
    @TableField(value = "createTime", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty(value = "更新时间（UTC）")
    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}
