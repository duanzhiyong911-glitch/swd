package com.swd.ljdw.function.pack.entity.pojo.Package;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description C端APP-捆绑套餐返参
 * @Author ZCone
 * @Since 2022/12/10 18:02
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ClientComposePackageVo {

    @ApiModelProperty(value = "套餐ids")
    private String packIds;

    @ApiModelProperty(value = "捆绑套餐名称")
    private String composePackName;

    @ApiModelProperty(value = "捆绑套餐类型：1.会员套餐服务")
    private Integer composePackType;

    @ApiModelProperty(value = "捆绑套餐等级：1.普通版 2.黄金版 3.白金版")
    private Integer composePackLevel;

    @ApiModelProperty(value = "捆绑套餐价格")
    private BigDecimal composePackPrice;

    @ApiModelProperty(value = "捆绑套餐月份")
    private Integer composePackMonth;

    @ApiModelProperty(value = "捆绑套餐内容")
    private String composePackContent;

    @ApiModelProperty(value = "捆绑套餐状态：0.未生效 1.生效")
    private Integer status;

    @ApiModelProperty(value = "捆绑套餐说明")
    private String remark;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}
