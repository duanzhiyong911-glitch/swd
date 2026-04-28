package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author lrk
 * @date 2025/6/19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupervisorDeviceAddResDto {

    @ApiModelProperty("关联失败的imei")
    private List<String> failedImeis;

}
