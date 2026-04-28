package com.swd.ljdw.device.entity.pojo.openApi;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

/**
 * @Description 对外api公共参数
 * @Author ZCone
 * @Since 2022/5/21 15:59
 */
@Data
@ToString
@ApiModel("对外api公共参数")
public class RequestVo {

    /**
     * secret_key
     */
    @ApiModelProperty(value = "密钥", example = "123456")
    private String secretKey;

    /**
     * 向量iv
     */
    @ApiModelProperty(value = "向量", example = "abcdef")
    private String iv;

    /**
     * 接口方法
     */
    @ApiModelProperty(value = "接口方法", example = "getCarInfo")
    private String method;

    /**
     * 业务参数
     */
    @ApiModelProperty(value = "业务参数", example = "{\"carId\":123}")
    private String params;
}