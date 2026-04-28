package com.swd.ljdw.function.pack.entity.pojo.profit;


import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 实体对象
 *
 * @author : hugc
 * @since 2023-01-26
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ProfitSharingConfig implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键，配置id
     */
    private Long id;

    /**
     * 服务商id
     */
    private Long serviceProviderId;

    /**
     * 类型，0：平台，1：普通服务商
     */
    private Integer type;

    /**
     * b端用户id
     */
    private Long bisUserId;

    /**
     * 分账比例，至少为1
     */
    private BigDecimal proportion;

    /**
     * 所属一级服务商的id（标记分账链路）
     */
    private Long belongServiceId;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;




}
