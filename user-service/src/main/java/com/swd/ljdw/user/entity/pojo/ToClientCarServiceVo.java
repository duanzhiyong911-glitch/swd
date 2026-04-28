package com.swd.ljdw.user.entity.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-车辆服务
 * @Author ZCone
 * @Since 2022/11/24 13:47
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientCarServiceVo {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "服务状态：1.付费 2.已激活未付费 3.体验期 4.体验到期 5.未激活")
    private Integer serviceStatus;

    @Deprecated
    private Integer serviceType;

    @ApiModelProperty(value = "体验期到期时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String expTime;

    @ApiModelProperty(value = "创建时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String createTime;

    @ApiModelProperty(value = "更新时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String updateTime;

    private String imei;
}
