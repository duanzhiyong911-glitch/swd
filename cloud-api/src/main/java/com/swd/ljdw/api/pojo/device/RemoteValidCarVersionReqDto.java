package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zcone
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RemoteValidCarVersionReqDto {
    /** 车辆id */
    @ApiModelProperty(value = "车辆id")
    private List<Long> carIds;

    @ApiModelProperty(value = "功能ID")
    private Long functionId;
}
