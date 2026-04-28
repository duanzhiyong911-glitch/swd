package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 车辆
 *
 * @author Leon
 * 2017年8月18日 下午5:48:32
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RemoteCarReqDto {

    /** 对象ID */
    @ApiModelProperty(value = "车辆id")
    private List<Long> objectIdList;

    /** 对象类型 */
    @ApiModelProperty(value = "用户id")
    private Integer objectType;

}
