package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/23 15:20
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarFenceBoundGroupReqDto {

    @ApiModelProperty("设备id列表")
    private List<Long> carIds;

    @ApiModelProperty("查询名称")
    private String search;

}
