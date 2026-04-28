package com.swd.ljdw.device.entity.pojo.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Jaffer
 */
@Data
public class DeviceImageVo {
    /**
     * 图片表Id
     */
    @ApiModelProperty(value = "图片表Id")
    private String imageId;
    /**
     * 图片类型,1:车辆图片
     */
    @ApiModelProperty(value = "图片类型")
    private Integer imageType;
    /**
     * 图片地址
     */
    @ApiModelProperty(value = "图片地址")
    private String url;

    @ApiModelProperty(value = "图片路径")
    private String imagePath;
}
