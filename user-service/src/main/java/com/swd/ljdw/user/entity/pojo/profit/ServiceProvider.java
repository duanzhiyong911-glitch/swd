package com.swd.ljdw.user.entity.pojo.profit;


import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 服务商
 *
 * @author : hugc
 * @since 2023-01-26
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ServiceProvider implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键，服务商id
     */
    private Long id;

    /**
     * 服务商名称
     */
    private String name;

    /**
     * 父级id，如果没有父级，为-1
     */
    private Long parentId;

    /**
     * 服务商层级，平台为0，服务商最多只能三级
     */
    private Integer level;

    /**
     * 累计人民币收入
     */
    private BigDecimal accruingAmountCny;

    /**
     * 累计美元收入
     */
    private BigDecimal accruingAmountUsd;

    /**
     * 服务商类型，0：平台，1：普通服务商
     */
    private Integer type;

    /**
     * 状态，0：可用，1：停用，2：删除
     */
    private Integer status;

    /**
     * B端用户id
     */
    private Long bisUserId;

    /**
     * 语音余量显示类型，0：M（默认），1：分钟，2：条数
     */
    private Integer voiceShowType;
    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    private Long entId;


}
