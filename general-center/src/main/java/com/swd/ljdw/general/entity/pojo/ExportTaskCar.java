package com.swd.ljdw.general.entity.pojo;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description 导出任务关联设备
 * @Author ZCone
 * @Since 2023/7/1 15:29
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("导出任务关联设备表")
@TableName("export_task_car")
public class ExportTaskCar {

    @ApiModelProperty(value = "导出任务关联设备id")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "导出任务id")
    @TableField("taskId")
    private Long taskId;

    @ApiModelProperty(value = "车辆id")
    @TableField("carId")
    private Long carId;

    @ApiModelProperty(value = "imei号")
    @TableField("imei")
    private String imei;

    @ApiModelProperty(value = "设备名称")
    @TableField("machineName")
    private String machineName;

    @ApiModelProperty(value = "创建时间（UTC）")
    @TableField(value = "createTime", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty(value = "更新时间（UTC）")
    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}
