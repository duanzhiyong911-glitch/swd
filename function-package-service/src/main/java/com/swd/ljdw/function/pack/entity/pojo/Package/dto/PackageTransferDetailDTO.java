package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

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
@ApiModel(value="PackageTransferDetailDTO", description="")
public class PackageTransferDetailDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    private Long id;

    /**
     * 记录id
     */
    @ApiModelProperty(value = "记录id")
    private Long recordId;

    /**
     * 功能id
     */
    @ApiModelProperty(value = "功能id")
    private Long funcId;

    /**
     * 功能名称
     */
    @ApiModelProperty(value = "功能名称")
    private String funcName;

    /**
     * 生效时间
     */
    @ApiModelProperty(value = "生效时间")
    private Date validTime;

    /**
     * 到期时间
     */
    @ApiModelProperty(value = "到期时间")
    private Date expireTime;

    /**
     * 剩余余量
     */
    @ApiModelProperty(value = "剩余余量")
    private String allowance;

//    /**
//     * 创建时间
//     */
//    @ApiModelProperty(value = "创建时间")
//    private Date createTime;
//
//    /**
//     * 更新时间
//     */
//    @ApiModelProperty(value = "更新时间")
//    private Date updateTime;




}
