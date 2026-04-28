package com.swd.ljdw.api.pojo.device.api;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description S711L对外api-入参
 * @Author ZCone
 * @Since 2022/9/19 15:25
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RemoteS711LMileageDto {

    /**
     * 设备id
     */
    @ApiModelProperty(value = "设备id")
    private List<Long> carIds;

    /**
     * imei
     */
    @ApiModelProperty(value = "imei")
    private List<String> imeis;

}
