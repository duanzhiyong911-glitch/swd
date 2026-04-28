package com.swd.ljdw.function.pack.entity.pojo.function;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author Jaffer
 */
@Data
public class ClientCarFunctionDto {
    @ApiModelProperty(value = "车辆功能关联id")
    private Long carFuncId;
    @ApiModelProperty(value = "车辆id")
    private Long carId;
    @ApiModelProperty(value = "是否开通，1：是 0：否")
    private Integer status;
    @ApiModelProperty(value = "过期时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireTime;
}
