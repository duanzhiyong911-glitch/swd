package com.swd.ljdw.function.pack.entity.pojo.device;

import com.swd.ljdw.function.pack.entity.pojo.car.ToClientCarStatusVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

/**
 * 设备信息和状态
 *
 * @author icxx
 * @version 1.0
 * @since 2023 -06-15 15:50:25
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DeviceAndStatusVO implements Comparable<DeviceAndStatusVO>{

    /**设备基本信息*/
    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "设备类型")
    private Integer machineType;

    @ApiModelProperty(value = "imei")
    private String imei;

    @ApiModelProperty(value = "车辆类型,1.4.0后不建议使用")
    private Integer carType;

    @ApiModelProperty(value = "车牌号")
    private String carNO;

    @ApiModelProperty(value = "sim卡号")
    private String simNO;

    @ApiModelProperty(value = "iccid")
    private String iccid;

    @ApiModelProperty(value = "激活时间", example = "yyyy-MM-dd UTC+8")
    private String activeTime;

    @ApiModelProperty(value = "添加时间", example = "yyyy-MM-dd UTC+8")
    private String joinTime;

    @ApiModelProperty(value = "更新时间", example = "yyyy-MM-dd UTC+8")
    private String updateTime;

    @ApiModelProperty(value = "用户服务时间", example = "yyyy-MM-dd UTC+8")
    private String serviceTime;

    @ApiModelProperty(value = "原用户服务时间", example = "yyyy-MM-dd UTC+8")
    private String serviceTimeOrigin;

    @ApiModelProperty(value = "原平台服务时间", example = "yyyy-MM-dd UTC+8")
    private String platformTime;

    @ApiModelProperty(value = "服务状态：1.服务激活（付费） 2.服务未激活（未付费）")
    private Integer serviceStatus;

    @ApiModelProperty(value = "C端服务到期时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String expTime;

    @ApiModelProperty(value = "是否到期：1.是 0.否")
    private Integer expired;

    @ApiModelProperty(value = "C端用户id")
    private Long toClientUserId;

    @ApiModelProperty(value = "C端用户名称")
    private String toClientUserName;

    @ApiModelProperty(value = "是否是无线")
    private Boolean wireless;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    /**设备状态信息*/
    private ToClientCarStatusVo carStatusVo;

    /** 新增字段 */
    @ApiModelProperty(value = "设备id")
    private Long deviceId;

    @ApiModelProperty(value = "好友备注")
    private String nickName;

    @ApiModelProperty(value = "真实昵称（v1.7）")
    private String realName;

    @ApiModelProperty(value = "手机号码，手机设备专用")
    private String linkPhone;

    @ApiModelProperty(value = "应用场景类型，1：手机、2：人员、3：牛羊、4：车载无线、5：车载有线带录音、6：车载有限无录音、7宠物")
    private Integer sceneType;

    @ApiModelProperty(value = "车辆图标类型")
    private Integer iconType;

    @ApiModelProperty(value = "好友或者车辆的图片")
    private String imageURL;

    @ApiModelProperty(value = "list状态 0：自己, 1：好友, 2:设备")
    private Integer listType;

    @ApiModelProperty(value = "是否绑定发起方（1.是 0.不是）")
    private Integer initiator;

    @ApiModelProperty(value = "是否有体验期（1.是 0.不是）")
    private Integer tryOut;

    @ApiModelProperty(value = "体验天数")
    private Integer tryOutDay;

    @ApiModelProperty(value = "最小定位时间，单位：s")
    private Integer minPointTime;

    @ApiModelProperty(value = "该设备是否已失效：1.是 0.否")
    private Integer isInvalidity;


    @Override
    public int compareTo(@NotNull DeviceAndStatusVO other) {

        if (this.listType != null && other.listType != null) {
            if (this.listType.equals(other.listType)) {
                // 在线状态为1的设备排在离线状态为0的设备前面
                if (this.carStatusVo != null && this.carStatusVo.getOnline() != null
                        && other.carStatusVo != null && other.carStatusVo.getOnline() != null) {
                    if (this.carStatusVo.getOnline().equals(other.carStatusVo.getOnline())) {
                        // 在线的设备中，速度大的排在前面
                        if (this.carStatusVo.getOnline() == 1 && this.carStatusVo.getSpeed() != null
                                && other.carStatusVo.getSpeed() != null) {
                            return other.carStatusVo.getSpeed().compareTo(this.carStatusVo.getSpeed());
                        }
                    } else {
                        return other.carStatusVo.getOnline().compareTo(this.carStatusVo.getOnline());
                    }
                } else if (this.carStatusVo != null && other.carStatusVo == null) {
                    // 有车辆状态的设备排在无车辆状态的设备前面
                    return -1;
                } else if (this.carStatusVo == null && other.carStatusVo != null) {
                    return 1;
                }
            } else {
                return this.listType.compareTo(other.listType);
            }
        }

        return -1;
    }

}
