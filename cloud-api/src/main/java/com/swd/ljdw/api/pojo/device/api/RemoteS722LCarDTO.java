package com.swd.ljdw.api.pojo.device.api;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description S722L对外api-入参
 * @Author ZCone
 * @Since 2022/9/19 15:25
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RemoteS722LCarDTO {


    /**
     * imei
     */
    @ApiModelProperty(value = "imei")
    private List<String> imeis;

    /**
     * 地图类型
     */
    @ApiModelProperty(value = "地图类型")
    private Integer mapType;
    
    @ApiModelProperty(value = "token")
    private String token;

}
