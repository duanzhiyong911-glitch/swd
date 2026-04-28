package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;


/**
 * 数据对象
 *
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="PackageTransferRecordDTO", description="")
public class PackageTransferRecordDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    private Long id;

    /**
     * 旧设备id
     */
    @ApiModelProperty(value = "旧设备id")
    private Long oldCarId;

    /**
     * 旧设备号
     */
    @ApiModelProperty(value = "旧设备号")
    private String oldImei;

    /**
     * 新设备id
     */
    @ApiModelProperty(value = "新设备id")
    private Long newCarId;

    /**
     * 新设备号
     */
    @ApiModelProperty(value = "新设备号")
    private String newImei;

    /**
     * 操作用户id
     */
    @TableField("operate_user_id")
    private Long operateUserId;

    /**
     * 操作用户
     */
    @ApiModelProperty(value = "操作用户")
    private String operateUser;

    /**
     * 操作账号
     */
    @ApiModelProperty(value = "操作账号")
    private String operateAccount;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 修改时间
     */
    @ApiModelProperty(value = "修改时间")
    private Date updateTime;

    /**
     * 逻辑删除(0.未删除，1.已删除)
     */
    @ApiModelProperty(value = "逻辑删除(0.未删除，1.已删除)")
    private Integer deleted;




}
