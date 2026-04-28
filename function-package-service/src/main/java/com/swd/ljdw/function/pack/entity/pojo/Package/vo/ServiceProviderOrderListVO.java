package com.swd.ljdw.function.pack.entity.pojo.Package.vo;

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
@ApiModel(value="ServiceProviderOrderListVO", description="服务商订单列表VO")
public class ServiceProviderOrderListVO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "序号")
    private Integer no;

    @ApiModelProperty(value = "充值单号（业务订单号）")
    private String busTradeNo;

    @ApiModelProperty(value = "充值者（用户名(账号)）")
    private String payer;

    @ApiModelProperty(value = "套餐类型 (1.基础服务类，2.免费赠送类，3.平台服务类，4.设备激活类，5.防盗录音服务,6.高清录音服务，7.轨迹服务，8.其他类，9.手机定位服务类\"")
    private String packType;

    @ApiModelProperty(value = "套餐名称")
    private String packName;

    @ApiModelProperty(value = "订单金额（包含符号）")
    private String amount;

    @ApiModelProperty(value = "支付方式：1.微信 2.支付宝 3.stripe国际支付 4.平台账户余额支付")
    private String type;

    @ApiModelProperty(value = "付款时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;

    @ApiModelProperty(value = "订单状态;1.已完成 2.待支付 3.已取消")
    private String status;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
