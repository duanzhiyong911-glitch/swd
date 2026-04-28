package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/23 16:48
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarsByDeptPageReqDto {

    @ApiModelProperty("组织ID")
    private Long entId;

    @ApiModelProperty("包含的设备列表(和notInCarIds不共存)")
    private List<Long> inCarIds;

    @ApiModelProperty("不包含的设备列表(和inCarIds不共存)")
    private List<Long> notInCarIds;

    @ApiModelProperty("页数")
    private Integer pageNO;

    @ApiModelProperty("页数大小")
    private Integer rowCount;

}
