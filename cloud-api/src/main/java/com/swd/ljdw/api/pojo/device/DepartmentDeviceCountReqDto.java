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
@ApiModel("获取部门直属设备数量接口请求实体")
public class DepartmentDeviceCountReqDto {
    @ApiModelProperty("部门id列表")
    private List<Long> deptIdList;
}
