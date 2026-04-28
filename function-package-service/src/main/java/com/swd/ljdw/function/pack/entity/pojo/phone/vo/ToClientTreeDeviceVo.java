package com.swd.ljdw.function.pack.entity.pojo.phone.vo;

import com.swd.ljdw.function.pack.entity.pojo.car.ToClientCarStatusVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.annotation.Id;

import java.util.Date;

/**
 * @author admin
 * 设备列表
 */
@Data
public class ToClientTreeDeviceVo {
    @Id
    @ApiModelProperty(name = "主键")
    private Long deviceId;
    /**
     * imei，唯一
     */
    @ApiModelProperty(name = "imei，唯一")
    private String imei;
    /**
     * 所属用户Id
     */
    @ApiModelProperty(name = "c端用户id")
    private Long toClientUserId;//
    /**
     * 设备名称
     */
    @ApiModelProperty(name = "设备名称")
    private String machineName;
    /**
     * 设备型号
     */
    @ApiModelProperty(name = "设备类型")
    private Integer machineType;
    /**
     * 激活时间
     */
    @ApiModelProperty(name = "激活时间")
    private Date activeTime;
    /**
     * 服务时间
     */
    @ApiModelProperty(name = "服务时间")
    private Date serviceTime;
    /**
     * 平台时间
     */
    @ApiModelProperty(name = "平台到期时间")
    private Date platformTime;
    /**
     * 服务状态
     */
    @ApiModelProperty(name = "服务状态")
    private Integer serviceState;
    /**
     * 设备状态
     */
    @ApiModelProperty(value = "设备状态")
    private ToClientCarStatusVo carStatusVo;
    /**
     * C端服务状态：1.服务激活（付费） 2.服务未激活（已激活未付费）
     */
    @ApiModelProperty(value = "C端服务状态：1.服务激活（付费） 2.服务未激活（已激活未付费）")
    private Integer serviceStatus;
    /**
     * C端服务到期时间
     */
    @ApiModelProperty(value = "C端服务到期时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String expTime;
    /**
     * 是否到期：1.是 0.否
     */
    @ApiModelProperty(value = "是否到期：1.是 0.否")
    private Integer expired;
    /**
     * 应用场景
     */
    @ApiModelProperty(name = "应用场景类型，1：手机、2：人员、3：牛羊、4：车载无线、5：车载有线带录音、6：车载有限无录音、7宠物")
    private Integer sceneType;//
    /**
     * sim卡号
     */
    @ApiModelProperty(name = "sim卡号")
    private String simNo;//
    /**
     * imsi号
     */
    @ApiModelProperty(name = "imsi号")
    private String imsi;//
    /**
     * iccid
     */
    @ApiModelProperty(name = "iccid")
    private String iccid;//
    /**
     * 用户信息
     */
    @ApiModelProperty(value = "用户类型")
    private Integer userType;//

    @ApiModelProperty(value = "用户姓名")
    private String toClientUserName;//

    @ApiModelProperty(value = "用户显示名称")
    private String nickName;//

    @ApiModelProperty(value = "联系人")
    private String linkMan;//

    @ApiModelProperty(value = "联系电话")
    private String linkPhone;//

    @ApiModelProperty(value = "头像地址")
    private String imageURL;//

}
