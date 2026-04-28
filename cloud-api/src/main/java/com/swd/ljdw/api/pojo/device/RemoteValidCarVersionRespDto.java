package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zcone
 */
@Data
public class RemoteValidCarVersionRespDto {
    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "当版本状态为 0：没有版本 2：版本到期 显示 该设备不支持该功能，请联系服务商升级/设备服务已过期，请联系服务商续订")
    private String remark;
}
