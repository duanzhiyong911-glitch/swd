package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 监管员设备查询参数
 *
 * @author lrk
 * @date 2025/6/19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SupervisorDeviceQueryDto extends CommonBaseReq {

    @ApiModelProperty("部门ID")
    private Long targetDeptId;

    @ApiModelProperty("监管员成员ID")
    private Long supervisorEmpId;

    @ApiModelProperty("设备名称或IMEI")
    private String searchValue;

}
