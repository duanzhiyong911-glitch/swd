package com.swd.ljdw.user.entity.pojo.profit;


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
public class ProfitSharingConfigVersion implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键，配置id
     */
    private Long id;

    /**
     * 企业id
     */
    private Long entId;

    /**
     * 企业名称
     */
    private String entName;

    /**
     * 上级企业id
     */
    private Long parentEntId;

    /**
     * 服务商层级，平台为0，服务商最多只能三级
     */
    private Integer level;

    /**
     * 类型，0：平台，1：普通服务商
     */
    private Integer type;

    /**
     * 分账比例，至少为1
     */
    private BigDecimal proportion;

    /**
     * 所属一级服务商的id（标记分账链路）
     */
    private Long belongServiceId;

    /**
     * 套餐一级分类，100：设备服务类、101：软件服务类、102：设备激活类
     */
    private Integer packClassify;
    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;






}
