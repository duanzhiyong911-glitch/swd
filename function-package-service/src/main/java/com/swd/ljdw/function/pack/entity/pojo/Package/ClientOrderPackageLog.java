package com.swd.ljdw.function.pack.entity.pojo.Package;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName ClientCustomPackage
 * @Description C端-自定义套餐日志表
 * @Author wuyz
 * @Date 2023/4/3 10:24
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "client_order_package_log")
public class ClientOrderPackageLog {

    @ApiModelProperty("主键id")
    @TableId(value = "id")
    private Long id;

    @ApiModelProperty("套餐id")
    @TableField(value = "pack_id")
    private Long packId;

    @ApiModelProperty("套餐名称")
    @TableField(value = "pack_name")
    private String packName;

    @ApiModelProperty("套餐类型")
    @TableField(value = "pack_type")
    private Integer packType;

    @ApiModelProperty("适用类型;0.有线 1.无线 2.all")
    @TableField(value = "wireless_type")
    private Integer wirelessType;

    @ApiModelProperty("是否为标配套餐;1.是 0.否")
    @TableField(value = "standard")
    private Integer standard;

    @ApiModelProperty("是否为通用套餐：1.是 0.否")
    @TableField(value = "universal")
    private Integer universal;

    @ApiModelProperty("指导价")
    @TableField(value = "guiding_price")
    private BigDecimal guidingPrice;

    @ApiModelProperty("开始时间")
    @TableField(value = "start_time")
    private Date startTime;

    @ApiModelProperty("结束时间")
    @TableField(value = "end_time")
    private Date endTime;

    @ApiModelProperty("套餐内容")
    @TableField(value = "pack_content")
    private String packContent;

    @ApiModelProperty("成本价")
    @TableField(value = "prime_price")
    private BigDecimal primePrice;

    @ApiModelProperty("销售价")
    @TableField(value = "sale_price")
    private BigDecimal salePrice;

    @ApiModelProperty("折扣")
    @TableField(value = "discount")
    private Integer discount;

    @ApiModelProperty("创建时间")
    @TableField(value = "create_time",fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty("更新时间")
    @TableField(value = "update_time",fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
