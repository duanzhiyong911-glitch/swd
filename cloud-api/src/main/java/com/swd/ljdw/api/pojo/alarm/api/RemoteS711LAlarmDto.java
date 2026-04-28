package com.swd.ljdw.api.pojo.alarm.api;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @Description S711L对外api-入参
 * @Author ZCone
 * @Since 2022/9/20 11:25
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class RemoteS711LAlarmDto extends PageDto {

    @ApiModelProperty(value = "设备id")
    private Long carId;

    @ApiModelProperty(value = "imei")
    private String imei;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

    @ApiModelProperty(value = "token", hidden = true)
    private TokenUser tokenUser;

}
