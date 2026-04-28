package com.swd.ljdw.device.entity.pojo.vo;


import com.swd.ljdw.device.entity.dto.OrderResDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * @author LSY
 * @since 2022/12/29
 */
@Data
@ApiModel(description = "指令类型")
public class OrderTypeVo {
    @ApiModelProperty("指令类型名称")
    private String orderTypeName;
    @ApiModelProperty("指令类型 (用于查询指令列表 0:查询指令 1:设置指令 2:更多指令 3:录音)")
    private Integer orderType;
    @ApiModelProperty("指令列表")
    private Set<OrderResDto> orderList;
}
