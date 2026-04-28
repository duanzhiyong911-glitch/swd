package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/4/19
 */
@Data
@ApiModel("设备数量接口响应实体")
public class StatisticDeviceCount {
    @ApiModelProperty("进货")
    private Integer restock;
    @ApiModelProperty("库存")
    private Integer stock;
    @ApiModelProperty("未用")
    private Integer notUsed;
    @ApiModelProperty("到期")
    private Integer expired;
    @ApiModelProperty("在线")
    private Integer online;
    @ApiModelProperty("离线")
    private Integer offline;
    @ApiModelProperty("管理员账号名称")
    private String userName;
}
