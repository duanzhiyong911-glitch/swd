package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/17 15:42
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteMachineTypeStaReqDto {

    @ApiModelProperty("组织id集合")
    private List<Long> entIds;

    @ApiModelProperty("是否admin账号")
    private Boolean isSub;

}
