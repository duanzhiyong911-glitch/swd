package com.swd.ljdw.user.entity.pojo.withdraw;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "AccountInfoDTO", description = "云账户订单状态实体")
public class GetOrderResponse {

    // 平台企业订单号
    @ApiModelProperty(value = "平台企业订单号")
    private String orderId;

    // 订单金额
    @ApiModelProperty(value = "订单金额")
    private String pay;

    // 综合服务主体 ID
    @ApiModelProperty(value = "综合服务主体 ID")
    private String brokerId;

    // 平台企业 ID
    @ApiModelProperty(value = "平台企业 ID")
    private String dealerId;

    // 姓名
    @ApiModelProperty(value = "姓名")
    private String realName;

    // 收款人账号
    @ApiModelProperty(value = "收款人账号")
    private String cardNo;

    // 身份证号码
    @ApiModelProperty(value = "身份证号码")
    private String idCard;

    // 手机号
    @ApiModelProperty(value = "手机号")
    private String phoneNo;

    // 订单状态码
    @ApiModelProperty(value = "订单状态码")
    private String status;

    // 订单详细状态码
    @ApiModelProperty(value = "订单详细状态码")
    private String statusDetail;

    // 订单状态码描述
    @ApiModelProperty(value = "订单状态码描述")
    private String statusMessage;

    // 订单详细状态码描述
    @ApiModelProperty(value = "订单详细状态码描述")
    private String statusDetailMessage;

    // 综合服务主体支付金额
    @ApiModelProperty(value = "综合服务主体支付金额")
    private String brokerAmount;

    // 综合服务平台流水号
    @ApiModelProperty(value = "综合服务平台流水号")
    private String ref;

    // 支付交易流水号
    @ApiModelProperty(value = "支付交易流水号")
    private String brokerBankBill;

    // 支付路径
    @ApiModelProperty(value = "支付路径")
    private String withdrawPlatform;

    // 订单接收时间，精确到秒
    @ApiModelProperty(value = "订单接收时间，精确到秒")
    private String createdAt;

    // 订单完成时间，精确到秒
    @ApiModelProperty(value = "订单完成时间，精确到秒")
    private String finishedTime;

    // 综合服务主体加成服务费
    @ApiModelProperty(value = "综合服务主体加成服务费")
    private String brokerFee;

    // 余额账户支出加成服务费
    @ApiModelProperty(value = "余额账户支出加成服务费")
    private String brokerRealFee;

    // 抵扣账户支出加成服务费
    @ApiModelProperty(value = "抵扣账户支出加成服务费")
    private String brokerDeductFee;

    // 订单备注
    @ApiModelProperty(value = "订单备注")
    private String payRemark;

    // 用户加成服务费
    @ApiModelProperty(value = "用户加成服务费")
    private String userFee;

    // 银行名称
    @ApiModelProperty(value = "银行名称")
    private String bankName;

    // 项目标识
    @ApiModelProperty(value = "项目标识")
    private String projectId;

    // 新就业形态劳动者 ID，该字段已废弃
    @ApiModelProperty(value = "新就业形态劳动者 ID，该字段已废弃")
    private String anchorId;

    // 描述信息，该字段已废弃
    @ApiModelProperty(value = "描述信息，该字段已废弃")
    private String notes;

    // 系统支付金额，该字段已废弃
    @ApiModelProperty(value = "系统支付金额，该字段已废弃")
    private String sysAmount;

    // 税费，该字段已废弃
    @ApiModelProperty(value = "税费，该字段已废弃")
    private String tax;

    // 系统支付费用，该字段已废弃
    @ApiModelProperty(value = "系统支付费用，该字段已废弃")
    private String sysFee;
}
