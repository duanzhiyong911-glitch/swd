package com.swd.ljdw.device.entity.dto.res;

import com.swd.ljdw.device.entity.dto.CarDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author LSY
 * @since 2024/9/18
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel (value = "根据imei列表查询设备详情响应参数")
public class SelectByImeiBatchResDto {

    @ApiModelProperty ("错误的imei列表（imei号不存在列表）")
    private List<String> errorImeis;
    @ApiModelProperty ("不存在的imei列表")
    private List<String> noImeis;
    @ApiModelProperty ("存在的正常imei列表")
    private List<CarDto> existCars;

    @ApiModelProperty ("用户到期时间晚于平台到期的imei列表")
    private List<String> outServiceTime;
    @ApiModelProperty ("已经存在目标客户下的imei列表")
    private List<String> includeImeis;
    @ApiModelProperty ("重复项imei列表")
    private List<String> duplicateImeis;

}
