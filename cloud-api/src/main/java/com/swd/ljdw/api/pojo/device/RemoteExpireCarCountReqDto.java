package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 16:23
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteExpireCarCountReqDto {

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "父级id")
    private Long parentId;

    @ApiModelProperty(value = "是否包含下级")
    private Boolean recursion;

    @ApiModelProperty(value = "服务状态")
    private Integer serviceState;

    @ApiModelProperty(value = "类型：0.平台时间 1.服务时间")
    private Integer type;

    @ApiModelProperty(value = "开始时间，单位：s")
    private Integer startTime;

    @ApiModelProperty(value = "结束时间，单位：s")
    private Integer endTime;

    public RemoteExpireCarCountReqDto(Long userId, Integer serviceState) {
        this.userId = userId;
        this.serviceState = serviceState;
    }

    public RemoteExpireCarCountReqDto(Long userId, Boolean recursion, Integer serviceState) {
        this.userId = userId;
        this.recursion = recursion;
        this.serviceState = serviceState;
    }

    public RemoteExpireCarCountReqDto(Long userId, Long parentId, Boolean recursion, Integer serviceState) {
        this.userId = userId;
        this.parentId = parentId;
        this.recursion = recursion;
        this.serviceState = serviceState;
    }
}
