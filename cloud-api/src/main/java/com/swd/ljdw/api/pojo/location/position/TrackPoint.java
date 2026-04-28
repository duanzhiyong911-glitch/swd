package com.swd.ljdw.api.pojo.location.position;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @Description 轨迹实体
 * @Author ldy
 * @Since 2022/11/15 10:36
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TrackPoint implements Serializable {

    @ApiModelProperty(value = "设备id")
    private Long deviceId;

    @ApiModelProperty(value = "应用场景类型，1：手机、2：人员/宠物、3：牛羊、4：车载有线、5：车载无线")
    private Integer sceneType;

    @ApiModelProperty(value = "imei")
    private String imei;

    @ApiModelProperty(value = "定位时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String pointDt;

    @ApiModelProperty(value = "定位方式")
    private Integer pointType;

    @ApiModelProperty(value = "经度")
    private Double lon;

    @ApiModelProperty(value = "纬度")
    private Double lat;

    @ApiModelProperty(value = "经度")
    private Double lonc;

    @ApiModelProperty(value = "纬度")
    private Double latc;

    @ApiModelProperty(value = "海拔高度")
    private Integer altitude;

    @ApiModelProperty(value = "扩展字段")
    private String exData;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "最后交互时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String dataDt;

    @ApiModelProperty(value = "速度")
    private Integer speed;

    @ApiModelProperty(value = "方向")
    private Integer dir;

    @ApiModelProperty(value = "是否是停车点")
    private Boolean isStop=false;

    @ApiModelProperty(value = "累计里程")
    private Long mileage;

    @ApiModelProperty(value = "停止时间")
    private Integer stopTime;

    // todo remove
    @ApiModelProperty(value = "经度")
    private Double lng;
}
