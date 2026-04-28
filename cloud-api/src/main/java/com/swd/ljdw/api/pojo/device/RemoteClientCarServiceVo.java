package com.swd.ljdw.api.pojo.device;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteClientCarServiceVo {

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
