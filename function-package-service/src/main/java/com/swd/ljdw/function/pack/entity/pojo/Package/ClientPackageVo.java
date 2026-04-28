package com.swd.ljdw.function.pack.entity.pojo.Package;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class ClientPackageVo {

    @ApiModelProperty(value = "套餐id")
    private Long packId;

    @ApiModelProperty(value = "套餐名称")
    private String packName;

    @ApiModelProperty(value = "套餐类型：0.基础套餐服务 1.防盗录音服务 2.轨迹服务 3.定位时间（上传间隔） 4.电子围栏服务 5.数据统计服务 6.平台报警服务")
    private Integer packType;

    @ApiModelProperty(value = "套餐类别：0.基础型 1.服务型 2.等级型 3.叠加型")
    private Integer category;

    @ApiModelProperty(value = "套餐等级：0.基础版 1.普通版 2.黄金版 3.白金版")
    private Integer level;

    @ApiModelProperty(value = "套餐价格")
    private BigDecimal price;

    @ApiModelProperty(value = "套餐月份：数字表示有多少个月份")
    private Integer month;

    @ApiModelProperty(value = "套餐内容参数：packType为1则表示录音时长；packType为2则表示可查询天数；packType为3则表示定位间隔；")
    private String param;

    @ApiModelProperty(value = "套餐内容")
    private String content;

    @ApiModelProperty(value = "套餐状态：1.启用 0.停用")
    private Integer status;

    @ApiModelProperty(value = "套餐说明")
    private String remark;

    @ApiModelProperty(value = "创建时间",example = "yyyy-mm-dd HH:mm:ss UTC")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty(value = "更新时间",example = "yyyy-mm-dd HH:mm:ss UTC")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    @ApiModelProperty(value = "设备id")
    private Long carId;

    @ApiModelProperty(value = "是否购买  1 开通 0 没开通")
    private Integer isBuy;

    @ApiModelProperty(value = "套餐到期时间",example = "yyyy-mm-dd HH:mm:ss UTC")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date packExpTime;

    @ApiModelProperty(value = "套餐剩余天数")
    private Integer packRemainDay;

    @ApiModelProperty(value = "基本套餐or捆绑套餐 1.基本 2.捆绑")
    private Integer baseOrCompose ;
}
