package com.swd.ljdw.device.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.config.SnowFlakeComponent;
import com.swd.ljdw.device.entity.dto.CarDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.Objects;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "saas-车辆版本关联表")
@TableName(value = "tcar_join")
public class CarJoin {

    @ApiModelProperty(value = "主键")
    @TableId(value = "carId", type = IdType.ASSIGN_ID)
    private Long carId;

    @ApiModelProperty(value = "entId")
    @TableField(value = "entId")
    private Long entId;

    @ApiModelProperty(value = "imei号")
    @TableField(value = "imei")
    private String imei;

    @ApiModelProperty(value = "carGroupId")
    @TableField(value = "carGroupId")
    private Long carGroupId;

    @ApiModelProperty(value = "version_id")
    @TableField(value = "version_id")
    private Long versionId;

    @ApiModelProperty(value = "machineType")
    @TableField(value = "machineType")
    private Integer machineType;

    @ApiModelProperty(value = "customExpireTime")
    @TableField(value = "customExpireTime", fill = FieldFill.INSERT)
    private Date customExpireTime;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "createTime", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}