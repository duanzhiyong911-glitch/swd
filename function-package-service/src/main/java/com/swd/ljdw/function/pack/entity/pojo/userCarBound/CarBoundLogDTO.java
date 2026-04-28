package com.swd.ljdw.function.pack.entity.pojo.userCarBound;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;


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
@ApiModel(value="CarBoundLogDTO", description="设备绑定日志")
public class CarBoundLogDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键id
     */
    @ApiModelProperty(value = "主键id")
    private Long id;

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
    @ApiModelProperty(value = "操作用户Id")
    private Long operateUserId;

    /**
     * 操作用户名称
     */
    @ApiModelProperty(value = "操作用户名称")
    private String operateUserName;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间", hidden = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;




}
