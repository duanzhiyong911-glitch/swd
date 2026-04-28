package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteDeviceReqDto {

    @ApiModelProperty(name = "主键")
    private Long id;
    @ApiModelProperty(name = "c端用户id")
    private Long userId;
    @ApiModelProperty(name = "设备型号")
    private Integer machineType;
    @ApiModelProperty(name = "设备名称")
    private String machineName;
    @ApiModelProperty(name = "应用场景类型，1：手机、2：人员/宠物、3：牛羊、4：车载有线、5：车载无线")
    private Integer sceneType;
    @ApiModelProperty(name = "imei，唯一")
    private String imei;
    @ApiModelProperty(name = "sim卡号")
    private String simNo;
    @ApiModelProperty(name = "imsi号")
    private String imsi;
    @ApiModelProperty(name = "iccid")
    private String iccid;
    @ApiModelProperty(name = "激活时间")
    private Date activeTime;
    @ApiModelProperty(name = "服务时间")
    private Date serviceTime;
    @ApiModelProperty(name = "平台时间")
    private Date platformTime;
    @ApiModelProperty(name = "备注")
    private String remark;
    @ApiModelProperty(name = "服务状态")
    private Integer serviceState;
    @ApiModelProperty(name = "创建时间")
    private Date createTime;
    @ApiModelProperty(name = "更新时间")
    private Date updateTime;

}
