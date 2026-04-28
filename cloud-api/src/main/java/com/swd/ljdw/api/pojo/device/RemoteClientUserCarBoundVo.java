package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author zcone
 */
@Data
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemoteClientUserCarBoundVo {

    @ApiModelProperty(value = "C端用户id")
    private Long userId;

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "是否绑定：1.是 0.否")
    private Integer isBound;

    @ApiModelProperty(value = "创建时间，UTC")
    private String createTime;

    @ApiModelProperty(value = "更新时间，UTC")
    private String updateTime;

}
