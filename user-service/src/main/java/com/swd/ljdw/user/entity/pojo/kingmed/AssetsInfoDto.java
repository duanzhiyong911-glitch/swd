package com.swd.ljdw.user.entity.pojo.kingmed;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 金域医学api入参
 * @Author ZCone
 * @Since 2022/8/5 13:51
 */
@Data
public class AssetsInfoDto extends TimeRangePageDto {

    /**
     * 资产id
     */
    @ApiModelProperty(value = "资产id")
    private Long assetsId;

    /**
     * imei号
     */
    @ApiModelProperty(value = "imei号")
    private String imei;

    /**
     * 资产名称
     */
    @ApiModelProperty(value = "资产名称")
    private String assetsName;

    /**
     * 产权归属
     */
    @ApiModelProperty(value = "产权归属")
    private String proprietary;

    /**
     * 设备类型
     */
    @ApiModelProperty(value = "设备类型")
    private String assetsType;

    /**
     * 归属部门
     */
    @ApiModelProperty(value = "归属部门")
    private String department;

    /**
     * 厂家简称
     */
    @ApiModelProperty(value = "厂家简称")
    private String producer;

    /**
     * 资产型号
     */
    @ApiModelProperty(value = "资产型号")
    private String models;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private String createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private String updateTime;


}
