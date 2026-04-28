package com.swd.ljdw.user.entity.pojo.withdraw.PresionalAuthAudit;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 个人实名审核
 * @Author: ZhangQin
 * @Date:   2023-10-10
 * @Version: V1.0
 */
@Data
@TableName("client_presional_auth_audit")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="PresionalAuthAudit", description="个人实名审核")
public class PresionalAuthAudit implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键id")
    private Long id;

    @TableField(value = "service_provider_id")
    @ApiModelProperty(value = "服务商id")
    private Long serviceProviderId;

    @TableField(value = "audit_number")
    @ApiModelProperty(value = "审核单号")
    private String auditNumber;

    @TableField(value = "name")
    @ApiModelProperty(value = "姓名")
    private String name;

    @TableField(value = "idcard_number")
    @ApiModelProperty(value = "法定代表人身份证号码")
    private String idcardNumber;

    @TableField(value = "phone_number")
    @ApiModelProperty(value = "手机号码")
    private String phoneNumber;

    @TableField(value = "idcard_front_url")
    @ApiModelProperty(value = "身份证-正面路径")
    private String idcardFrontUrl;

    @TableField(value = "idcard_back_url")
    @ApiModelProperty(value = "身份证-反面路径")
    private String idcardBackUrl;

    @TableField(value = "apply_user_id")
    @ApiModelProperty(value = "申请人用户id")
    private Long applyUserId;

    @TableField(value = "audit_user_id")
    @ApiModelProperty(value = "审核人用户id")
    private Long auditUserId;

    @TableField(value = "status")
    @ApiModelProperty(value = "审核状态，0：审核中，1：审核通过，2：审核不通过")
    private Integer status;

    @TableField(value = "audit_result")
    @ApiModelProperty(value = "审核结果，0：同意，1：不同意")
    private Integer auditResult;

    @TableField(value = "review_comments")
    @ApiModelProperty(value = "审核意见")
    private String reviewComments;

    @TableField(value = "create_time")
//    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @TableField(value = "update_time")
//    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    @TableField(value = "deleted")
    @ApiModelProperty(value = "逻辑删除(0.未删除，1.已删除)")
    private Integer deleted;
}
