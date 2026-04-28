package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import java.util.List;

@Data
@ToString
public class ListCarGroupsByEntIdsReq {

    @ApiModelProperty(value = "目标组织id集合")
    private List<Long> entIds;

}
