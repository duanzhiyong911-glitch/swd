package com.swd.ljdw.user.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author lrk
 * @date 2025/12/10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomFieldDictQueryReq {

    @ApiModelProperty(value = "模块类型，1：监控列表，2：监控地图,3:工具浮窗")
    private Integer moduleType;

}
