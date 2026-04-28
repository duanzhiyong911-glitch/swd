package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/26 14:24
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteDeviceResDto {

    @ApiModelProperty(value = "主键")
    private Long id;
    @ApiModelProperty(value = "c端用户id")
    private Long userId;
    @ApiModelProperty(value = "设备型号")
    private Integer machineType;
    @ApiModelProperty(value = "设备名称")
    private String machineName;
    @ApiModelProperty(value = "应用场景类型，1：手机、2：人员/宠物、3：牛羊、4：车载有线、5：车载无线")
    private Integer sceneType;
    @ApiModelProperty(value = "imei，唯一")
    private String imei;
    @ApiModelProperty(value = "sim卡号")
    private String simNo;
    @ApiModelProperty(value = "imsi号")
    private String imsi;
    @ApiModelProperty(value = "iccid")
    private String iccid;
    @ApiModelProperty(value = "激活时间")
    private Date activeTime;
    @ApiModelProperty(value = "服务时间")
    private Date serviceTime;
    @ApiModelProperty(value = "平台时间")
    private Date platformTime;
    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "服务状态")
    private Integer serviceState;
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
    @ApiModelProperty(value = "是否删除 0否 1是")
    private Integer deleted;
    
}
