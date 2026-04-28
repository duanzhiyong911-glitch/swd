package com.swd.ljdw.location.entity.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName ClientFunctionServerTime
 * @Author wuyz
 * @Date 2023/6/15 14:27
 **/
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "功能服务时长")
public class ClientFunctionServerTime {

    @ApiModelProperty(name = "id")
    private Long id;

    @ApiModelProperty(name = "设备功能关联id")
    private Long carFuncId;

    @ApiModelProperty(name = "生效时间")
    private Date validTime;

    @ApiModelProperty(name = "过期时间")
    private Date expireTime;

    @ApiModelProperty(name = "创建时间")
    private Date createTime;

    @ApiModelProperty(name = "更新时间")
    private Date updateTime;
}
