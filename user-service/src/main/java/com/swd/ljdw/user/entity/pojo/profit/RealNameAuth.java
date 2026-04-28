package com.swd.ljdw.user.entity.pojo.profit;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 实名认证表
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("client_real_name_auth")
public class RealNameAuth implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键
     */
    @TableId("id")
    private Long id;

    /**
     * 服务商id
     */
    @TableField("service_provider_id")
    private Long serviceProviderId;

    /**
     * 营业执照路径
     */
    @TableField("business_license_url")
    private String businessLicenseUrl;

    /**
     * 企业名称
     */
    @TableField("business_name")
    private String businessName;

    /**
     * 统一社会信用代码
     */
    @TableField("credit_code")
    private String creditCode;

    /**
     * 法定代表人姓名
     */
    @TableField("legal_representative")
    private String legalRepresentative;

    /**
     * 身份证-正面路径
     */
    @TableField("idcard_front_url")
    private String idcardFrontUrl;

    /**
     * 身份证-反面路径
     */
    @TableField("idcard_back_url")
    private String idcardBackUrl;

    /**
     * 法定代表人身份证号码
     */
    @TableField("idcard_number")
    private String idcardNumber;

    /**
     * 手机号码
     */
    @TableField("phone_number")
    private String phoneNumber;

    /**
     * 类型 0.个人认证 1.企业认证
     */
    @TableField("type")
    private Integer type;

    /**
     * 认证状态，0：未认证，1：认证中，2：已认证，3：认证失败
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private Date updateTime;

    /**
     * 是否删除（1.是 0.否）
     */
    @TableField("deleted")
    private Integer deleted;




}
