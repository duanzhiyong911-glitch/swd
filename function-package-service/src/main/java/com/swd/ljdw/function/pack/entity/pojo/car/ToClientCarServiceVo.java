package com.swd.ljdw.function.pack.entity.pojo.car;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @Description C端APP-车辆服务
 * @Author ZCone
 * @Since 2022/11/24 13:47
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ToClientCarServiceVo {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "服务状态：1.付费（服务激活） 2.已激活未付费（服务未激活）")
    private Integer serviceStatus;

    @Deprecated
    private Integer serviceType;

    @ApiModelProperty(value = "服务有效期", example = "yyyy-MM-dd HH:mm:ss UTC")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String expTime;

    @ApiModelProperty(value = "创建时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createTime;

    @ApiModelProperty(value = "更新时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String updateTime;

    private String imei;
}
