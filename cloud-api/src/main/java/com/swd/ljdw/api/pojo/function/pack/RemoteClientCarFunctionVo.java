package com.swd.ljdw.api.pojo.function.pack;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author zcone
 */
@Data
public class RemoteClientCarFunctionVo {
    @ApiModelProperty(value = "车辆功能关联id")
    private Long carFuncId;
    @ApiModelProperty(value = "车辆id")
    private Long carId;
    @ApiModelProperty(value = "功能id")
    private Long funcId;
    @ApiModelProperty(value = "是否开通，1：是 0：否")
    private Integer status;
    @ApiModelProperty(value = "过期时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireTime;
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
