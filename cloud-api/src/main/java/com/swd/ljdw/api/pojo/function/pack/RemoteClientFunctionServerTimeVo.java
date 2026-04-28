package com.swd.ljdw.api.pojo.function.pack;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zcone
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "功能服务时长")
public class RemoteClientFunctionServerTimeVo {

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
