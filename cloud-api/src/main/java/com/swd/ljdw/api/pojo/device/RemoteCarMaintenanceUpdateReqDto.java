package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author Jaffer
 * 车辆保养消息批量更新已读请求实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RemoteCarMaintenanceUpdateReqDto {
    @ApiModelProperty(value = "车辆保养消息id列表")
    private List<String> ids;
    @ApiModelProperty(value = "用户id")
    private Long userId;
    @ApiModelProperty(value = "用户类型")
    private Integer userType;
}
