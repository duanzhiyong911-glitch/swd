package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/28 19:26
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteOrderLogReqDto {

    @ApiModelProperty("用户类型")
    private Integer userType;

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("指令类型")
    private List<Integer> orderTypes;

    @ApiModelProperty("页数")
    private Integer pageNO = 1;

    @ApiModelProperty("页数大小")
    private Integer rowCount = 20;

}
