package com.swd.ljdw.device.entity.dto.res;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/4
 */
@Data
@ApiModel("服务商设备搜索分页响应实体")
public class SearchServiceProviderDevicePageResDto {
    @ApiModelProperty("设备id")
    @JsonSerialize(using = ToStringSerializer.class)
    @ExcelIgnore
    private Long carId;
    @ApiModelProperty("设备名称")
    @ExcelProperty(index = 0)
    private String machineName;
    @ApiModelProperty("imei")
    @ExcelProperty(index = 1)
    private String imei;
    @ApiModelProperty("设备型号")
    @ExcelIgnore
    private Integer machineType;
    @ApiModelProperty("设备型号名称")
    @ExcelProperty(index = 2)
    private String machineTypeName;
    @ApiModelProperty("套餐属性")
    @ExcelProperty(index = 3)
    private String packageState;
    @ApiModelProperty("状态")
    @ExcelProperty(index = 4)
    private String state;
    @ApiModelProperty("绑定手机")
    @ExcelProperty(index = 5)
    private String boundPhone;
    @ApiModelProperty("分组")
    @ExcelProperty(index = 6)
    private String groupName;
    @ApiModelProperty("激活时间")
    @ExcelProperty(index = 7)
    private String activeTime;
    @ApiModelProperty("到期时间")
    @ExcelProperty(index = 8)
    private String expireTime;
    @ApiModelProperty("设备类型归属：1.宠物 2.车")
    private Integer machineTypeAscription;

    @ApiModelProperty("外接电源电压(mv)")
    @ExcelIgnore
    private Long voltage;
    @ApiModelProperty("超速阈值")
    @ExcelIgnore
    private Double overSpeedingThreshold;
    @ApiModelProperty("销售时间")
    @ExcelIgnore
    private String saleTime;
    @ApiModelProperty("导入时间")
    @ExcelIgnore
    private String joinTime;
    @ApiModelProperty("一路温度(℃)")
    @ExcelIgnore
    private Double temperatureOne;
    @ApiModelProperty("设备图标")
    @ExcelIgnore
    private Integer carType;
    @ApiModelProperty("经度")
    @ExcelIgnore
    public Double lon;
    @ApiModelProperty("纬度")
    @ExcelIgnore
    public Double lat;
    @ApiModelProperty("经度(坐标系转换后)")
    @ExcelIgnore
    public Double lonc;
    @ApiModelProperty("纬度(坐标系转换后)")
    @ExcelIgnore
    public Double latc;
    @ApiModelProperty("备注")
    @ExcelIgnore
    public String remark;
}
