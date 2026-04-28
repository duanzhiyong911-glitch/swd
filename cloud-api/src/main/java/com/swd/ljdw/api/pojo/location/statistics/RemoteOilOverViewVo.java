package com.swd.ljdw.api.pojo.location.statistics;

import com.swd.ljdw.api.pojo.device.OilStaBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description OilOverViewVo
 * @Author wangyi
 * @Date 2024-07-15
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RemoteOilOverViewVo {
    @ApiModelProperty(value = "设备总数")
    private Integer totalMachineCount;
    @ApiModelProperty(value = "总油耗")
    private Double totalOilConsumption;
    @ApiModelProperty(value = "总里程")
    private Double totalMileage;
    @ApiModelProperty(value = "总加油量")
    private Double totalOilRefuel;
    @ApiModelProperty(value = "总偷油量")
    private Double totalOilSteal;
    @ApiModelProperty(value = "油量列表")
    private List<OilStaBo> oilStaBoList;
}
