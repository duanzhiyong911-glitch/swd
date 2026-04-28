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
@TableName(value = "t_saas_car_version")
public class SaasCarVersion {

    @ApiModelProperty(value = "主键id")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "车辆id")
    @TableField(value = "car_id")
    private Long carId;

    @ApiModelProperty(value = "imei号")
    @TableField(value = "imei")
    private String imei;

    @ApiModelProperty(value = "版本id")
    @TableField(value = "version_id")
    private Long versionId;

    @ApiModelProperty(value = "是否终身")
    @TableField(value = "lifetime")
    private Boolean lifetime;

    @ApiModelProperty(value = "版本服务状态：1.未启用 2.启用中 3.已到期")
    @TableField(value = "status")
    private Integer status;

    @ApiModelProperty(value = "逻辑删除：1.是 0.否")
    @TableField(value = "deleted")
    @TableLogic
    private Integer deleted;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    public static SaasCarVersion getInstanceForImport(CarDto car, Long funcPackId, Integer lifetime) {
        SaasCarVersion saasCarVersion = new SaasCarVersion();
        saasCarVersion.setId(SnowFlakeComponent.getInstance().nextId());
        saasCarVersion.setCarId(car.getCarId());
        saasCarVersion.setImei(car.getImei());
        saasCarVersion.setVersionId(funcPackId);
        saasCarVersion.setLifetime(Objects.equals(YesOrNoConstant.YES, lifetime));
        saasCarVersion.setStatus(1);
        saasCarVersion.setDeleted(0);
        saasCarVersion.setCreateTime(DateTimeUtil.getUTCDate());
        saasCarVersion.setUpdateTime(DateTimeUtil.getUTCDate());
        return saasCarVersion;
    }
}