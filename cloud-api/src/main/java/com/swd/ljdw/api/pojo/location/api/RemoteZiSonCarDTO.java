package com.swd.ljdw.api.pojo.location.api;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description 长沙德尚对外api-接口入参
 * @Author ZCone
 * @Since 2023/3/9 14:56
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RemoteZiSonCarDTO {

    /**
     * imei号
     */
    @ApiModelProperty(value = "imei号")
    private List<String> imeis;

    private Integer userType;

    private Long userId;

    @ApiModelProperty(value = "相对UTC时间秒数")
    private Integer timeZoneSecond;



}
