package com.swd.ljdw.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author ch
 * @since 2024-11-05
 */
@Getter
@Setter
@Builder
@Accessors(chain = true)
@TableName("t_supervisor_device_relation")
@ApiModel(value = "SupervisorDeviceRelation对象")
public class SupervisorDeviceRelation implements Serializable {

    public static final String SUPERVISOR_EMP_ID_COLUMN = "supervisor_emp_id";

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("监管员成员ID")
    @TableField(SUPERVISOR_EMP_ID_COLUMN)
    private Long supervisorEmpId;

    @ApiModelProperty("设备ID")
    @TableField("car_id")
    private Long carId;

    @ApiModelProperty("企业ID")
    @TableField("ent_id")
    private Long entId;

    @ApiModelProperty("创建人成员ID")
    @TableField("create_emp_id")
    private Long createEmpId;

    @ApiModelProperty("IMEI")
    @TableField("imei")
    private String imei;

    @ApiModelProperty("设备名称")
    @TableField("machine_name")
    private String machineName;

    @ApiModelProperty("设备类型ID")
    @TableField("machine_type_id")
    private Integer machineType;

}

