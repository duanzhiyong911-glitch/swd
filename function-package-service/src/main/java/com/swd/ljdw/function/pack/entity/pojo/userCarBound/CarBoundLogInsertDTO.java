package com.swd.ljdw.function.pack.entity.pojo.userCarBound;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;


/**
 * 设备绑定日志
 *
 * @author : icxx
 * @since 2023-09-14
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Builder
@ApiModel(value="CarBoundLogInsertDTO", description="设备绑定日志插入数据")
public class CarBoundLogInsertDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * imei
     */
    @ApiModelProperty(value = "imei")
    private String imei;

    /**
     * 设备类型
     */
    @ApiModelProperty(value = "设备类型")
    private String machineType;

    /**
     * 设备名称
     */
    @ApiModelProperty(value = "设备名称")
    private String machineName;

    /**
     * 操作类型（0：绑定,1:解绑）
     */
    @ApiModelProperty(value = "操作类型（0：绑定,1:解绑）")
    private Integer operateType;

    /**
     * 操作用户Id
     */
    @ApiModelProperty(value = "操作用户Id", hidden = true)
    private Long operateUserId;

    /**
     * 操作用户名称
     */
    @ApiModelProperty(value = "操作用户名称", hidden = true)
    private String operateUserName;
}
