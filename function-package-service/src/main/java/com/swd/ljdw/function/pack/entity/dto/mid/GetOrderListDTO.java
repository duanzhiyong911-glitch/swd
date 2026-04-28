package com.swd.ljdw.function.pack.entity.dto.mid;

import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @ClassName GetOrderListDTO
 * @Author wuyz
 * @Date 2022/11/17 14:31
 **/
@Data
public class GetOrderListDTO extends CommonBaseReq {

    @ApiModelProperty(value = "创建开始时间")
    private Date startCreateTime;

    @ApiModelProperty(value = "创建结束时间")
    private Date endCreateTime;

    @ApiModelProperty(value = "付款开始时间")
    private Date startPayTime;

    @ApiModelProperty(value = "付款结束时间")
    private Date endPayTime;

    @ApiModelProperty(value = "充值者")
    private String payUser;

    @ApiModelProperty(value = "设备号")
    private String equipmentNumber;

    @ApiModelProperty(value = "套餐类型 (1.基础服务类，2.免费赠送类，3.平台服务类，4.设备激活类，5.防盗录音服务,6.高清录音服务，7.轨迹服务，8.其他类，9.手机定位服务类")
    private Integer packageType;

    @ApiModelProperty(value = "套餐名称")
    private String packageName;

    @ApiModelProperty(value = "付款方式")
    private Integer payType;

    @ApiModelProperty(value = "订单状态")
    private Integer orderStatus;

    @ApiModelProperty(value = "订单号")
    private String outTradeNo;

    @ApiModelProperty(value = "支付单号")
    private String tradeNo;

    @ApiModelProperty(value = "设备服务商")
    private Long equipmentServer;

    @ApiModelProperty(value = "包含下级 是：true 否：false")
    private Boolean includeSon;

    @ApiModelProperty(value = "父级链路")
    private String parentLink;

    @ApiModelProperty(value = "下级服务商id列表")
    private List<Long> subordinateList;

    @ApiModelProperty(value = "支付者id")
    private Long payUserId;

    @ApiModelProperty(value = "iccid")
    private String iccid;

    @ApiModelProperty(value = "imeis")
    private List<String> imeis;

    public void setImeis(String imeis) {
        if (!CharSequenceUtil.isEmpty(imeis)) {
            String[] arr = imeis.split(",|，");
            this.imeis = Arrays.asList(arr);
        }
    }
}
