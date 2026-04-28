package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2024/3/1
 */
@Data
@ApiModel("企业设备数量接口响应实体")
@NoArgsConstructor
@AllArgsConstructor
public class StatisticEnterpriseDeviceCount {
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

    public static final StatisticEnterpriseDeviceCount DEFAULT = new StatisticEnterpriseDeviceCount(0, 0, 0, 0, 0, 0);
}
