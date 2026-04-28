package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarsByDeptReqDto {

    @ApiModelProperty(value = "组织id")
    private Long entId;

    @ApiModelProperty(value = "是否激活")
    private Boolean active;

}
