package com.swd.ljdw.function.pack.entity.pojo.carFence;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 获取区域围栏可选择区域列表VO
 *
 * @author icxx
 * @version 1.0
 * @since 2022 -11-15 14:57:56
 */
@ApiModel(value="ToClientAreaVo", description="获取区域围栏可选择区域列表VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ToClientAreaVo {

    /**
     * 行政编码
     */
    @ApiModelProperty(value = "行政编码")
    private String adcode;

    /**
     * 经度
     */
    @ApiModelProperty(value = "经度")
    private String lon;

    /**
     * 纬度
     */
    @ApiModelProperty(value = "纬度")
    private String lat;

    /**
     * 名称
     */
    @ApiModelProperty(value = "名称")
    private String name;

    /**
     * 0 国家， 1 省， 2 市  3 县
     */
    @ApiModelProperty(value = "0 国家， 1 省， 2 市  3 县")
    private Integer level;


    /**
     * 父级行政编码
     */
    @ApiModelProperty(value = "父级行政编码")
    private String parent;


    @ApiModelProperty(value = "initial")
    private String initial;

}
