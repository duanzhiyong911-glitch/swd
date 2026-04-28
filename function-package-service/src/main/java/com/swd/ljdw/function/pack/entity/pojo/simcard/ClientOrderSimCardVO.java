package com.swd.ljdw.function.pack.entity.pojo.simcard;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description C端订单sim卡
 * @Author ZCone
 * @Since 2023/7/24 16:56
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_order_sim_card")
public class ClientOrderSimCardVO {

    @ApiModelProperty("主键id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty("订单id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long orderId;

    @ApiModelProperty("支付id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long payId;

    @ApiModelProperty("iccid")
    private String iccid;

    @ApiModelProperty("订购时长")
    private Integer subscribeTime;

    @ApiModelProperty("是否已订购：0.否 1.是")
    private Integer subscribed;

    @ApiModelProperty("流水号")
    private String tradeNo;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

}
