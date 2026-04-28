package com.swd.ljdw.function.pack.entity.pojo.phone;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName PhonePosition
 * @Description 定位数据包
 * @Author wuyz
 * @Date 2023/6/16 14:16
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PhonePosition {

    /** 方向 */
    @ApiModelProperty(value = "方向")
    private Integer dir;

    /** imei号 */
    @ApiModelProperty(value = "imei号")
    private String imei;

    /** 纬度 */
    @ApiModelProperty(value = "纬度")
    private Double lat;

    /** 经度 */
    @ApiModelProperty(value = "经度")
    private Double lon;

    /** 定位时间(UTC) */
    @ApiModelProperty(value = "定位时间,时间戳(UTC)")
    private long pointDt;

    /** 定位类型，1：GPS、3：基站、4：wifi、2：北斗、6：app_ios、7：app_android */
    @ApiModelProperty(value = "定位类型，1：GPS、3：基站、4：wifi、2：北斗、6：app_ios、7：app_android")
    private Integer pointType;

    /** 步数 */
    @ApiModelProperty(value = "步数")
    private String stepNumber;

    /** 高程 */
    @ApiModelProperty(value = "高程")
    private Integer altitude;

    /** 信号强度 */
    @ApiModelProperty(value = "信号强度")
    private Double signalStrength;

    /** 登录的token */
    @ApiModelProperty(value = "登录的token")
    private String token;

    /** 电量 */
    @ApiModelProperty(value = "电量")
    private Integer electricQuantity;

    /** 状态 */
    @ApiModelProperty(value = "状态")
    private String status;

    private String exData;


}
