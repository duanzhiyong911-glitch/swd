package com.swd.ljdw.user.entity.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author 20438
 */
@Data
@ApiModel("定制应用列表VO")
public class CustomAppListVO {

    @ApiModelProperty("定制应用ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty("图标")
    private String logo;

    @ApiModelProperty("应用名称")
    private String appName;

    @ApiModelProperty("应用类型 1:PC 2:APP 3:PC&APP")
    private Integer customScope;

    @ApiModelProperty("所属客户")
    private String entName;

    @ApiModelProperty("状态 0:待发布 1:已发布")
    private Integer status;

    @ApiModelProperty("PC登录框logo路径")
    private String pcLoginLogoPath;

    @ApiModelProperty("APP启动页logo 2倍图")
    private String appLaunchLogo2xPath;

    @ApiModelProperty("创建时间")
    private String createTime;
}


