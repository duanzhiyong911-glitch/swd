package com.swd.ljdw.function.pack.entity.pojo.profit;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;


/**
 * 分账配置日志表
 *
 * @author : hugc
 * @since 2023-01-26
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="ProfitSharingConfinLogDTO", description="分账配置日志表")
public class ProfitSharingConfigLogDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键，配置变更id
     */
    @ApiModelProperty(value = "主键，配置变更id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 服务商id
     */
    @ApiModelProperty(value = "服务商id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long serviceProviderId;

    /**
     * 修改类型，1：页面修改；2：客户转移；3：删除客户
     */
    @ApiModelProperty(value = "修改类型，1：页面修改；2：客户转移；3：删除客户")
    private Integer type;

    /**
     * 修改详细
     */
    @ApiModelProperty(value = "修改详细")
    private String detail;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;




}
