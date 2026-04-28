package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/2/29
 */
@Data
@ApiModel("获取企业直属设备数量接口请求实体")
public class EnterpriseDeviceCountReqDto {
    @ApiModelProperty("企业id列表")
    private List<Long> entIdList;
}
