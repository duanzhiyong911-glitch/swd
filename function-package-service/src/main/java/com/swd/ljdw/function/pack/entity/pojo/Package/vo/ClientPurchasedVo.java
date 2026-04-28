package com.swd.ljdw.function.pack.entity.pojo.Package.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class ClientPurchasedVo {
    @ApiModelProperty("imei")
    private String imei;
    @ApiModelProperty("车辆id")
    private Long carId;
    @ApiModelProperty("车辆名称")
    private String machineName;
    @ApiModelProperty("是否过期 0 未过期 1 已过期")
    private Integer expired;
    @ApiModelProperty("过期时间")
    private String expTime;
    @ApiModelProperty("套餐id，主键")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long packId;
    @ApiModelProperty("套餐名称")
    private String packName;
    @ApiModelProperty("套餐类型：1.基础服务类 2.免费赠送类 3.平台服务类 4.设备激活类 5.防盗录音服务 6.高清录音服务 7.轨迹服务")
    private Integer packType;
    @ApiModelProperty("适用类型：0.有线 1.无线 2.all")
    private Integer wirelessType;
    @ApiModelProperty("是否为标配套餐：1.是 0.否")
    private Integer standard;
    @ApiModelProperty("是否为通用套餐：1.是 0.否")
    private Integer universal;
    @ApiModelProperty("套餐状态：1.生效 0.失效")
    private Integer packStatus;
    @ApiModelProperty("指导价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal guidingPrice;
    @ApiModelProperty("成本价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal primePrice;
    @ApiModelProperty("套餐内容")
    private String packContent;
    @ApiModelProperty("套餐开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    @ApiModelProperty("套餐结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
    @ApiModelProperty("销售价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal salePrice;
    @ApiModelProperty("折扣(%)")
    private Integer discount;
    @ApiModelProperty("实际销售价：销售价*折扣")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal actualPrice;
    @ApiModelProperty("0 未购买 1 已购买")
    private Integer isBuy;

}
