package com.swd.ljdw.device.entity.po;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @author LSY
 * @since 2022/12/29
 */
@Data
public class TerminalOrder {
    @ApiModelProperty(value = "订单id")
    private Long orderId;

    @ApiModelProperty(value = "设备类型id")
    private Integer machineTypeId;

    @ApiModelProperty(value = "指令类型")
    private Integer orderType;
    private String orderTypeTransCode;
    private String orderGroupTranscode;
    private Integer controlType;
    private String orderTransCode;
    private String orderTemplate;
    private String remarkTransCode;
    private String orderLogKey;

    @ApiModelProperty(value = "显示内容")
    private Integer display;

    private Boolean checkPassword;

    private String permission;

    @ApiModelProperty(value = "排序")
    private Integer sort;
    private String switchParameterKey;

    private Boolean supplyConfirmMsg;
}
