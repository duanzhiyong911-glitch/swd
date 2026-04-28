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

/**
 * 账户变更记录VO
 * @author zhangqin
 * @since 2023年8月6日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="AccountChangeRecordsVO", description="账户变更记录VO")
public class AccountChangeRecordsVO implements Serializable {
    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;

    /**
     * 记录单号
     */
    @ApiModelProperty(value = "记录单号")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 类型（1企业账号，2个人账号）
     */
    @ApiModelProperty(value = "类型（1企业账号，2个人账号）")
    private Integer type;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private String createTime;
}
