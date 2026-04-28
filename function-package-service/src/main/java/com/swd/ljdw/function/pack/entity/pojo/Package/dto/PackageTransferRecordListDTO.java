package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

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
 * @author zhangqin
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="PackageTransferRecordListDTO", description="套餐转移记录列表dto")
public class PackageTransferRecordListDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "记录表主键id")
    private String id;

    /**
     * 旧设备号
     */
    @ApiModelProperty(value = "旧设备号")
    private String oldImei;

    /**
     * 新设备号
     */
    @ApiModelProperty(value = "新设备号")
    private String newImei;

    /**
     * 操作账号
     */
    @ApiModelProperty(value = "操作账号")
    private String operateAccount;

    /**
     * 操作用户
     */
    @ApiModelProperty(value = "操作用户")
    private String operateUser;

    @ApiModelProperty(value = "操作时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
