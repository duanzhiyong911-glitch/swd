package com.swd.ljdw.location.feign.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName DeviceDto
 * @Description 设备表
 * @Author wuyz
 * @Date 2023/6/13 11:44
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "设备表",description = "")
public class DeviceDto {
    /** 主键 */
    @ApiModelProperty(name = "主键",notes = "")
    private Long id ;
    /** c端用户id */
    @ApiModelProperty(name = "c端用户id",notes = "")
    private Long userId ;
    /** 设备型号 */
    @ApiModelProperty(name = "设备型号",notes = "")
    private Integer machineType ;
    /** 设备名称 */
    @ApiModelProperty(name = "设备名称",notes = "")
    private String machineName ;
    /** 应用场景类型，1：手机、2：人员/宠物、3：牛羊、4：车载有线、5：车载无线 */
    @ApiModelProperty(name = "应用场景类型，1：手机、2：人员/宠物、3：牛羊、4：车载有线、5：车载无线",notes = "")
    private Integer sceneType;
    /** imei，唯一 */
    @ApiModelProperty(name = "imei，唯一",notes = "")
    private String imei ;
    /** sim卡号 */
    @ApiModelProperty(name = "sim卡号",notes = "")
    private String simNo ;
    /** imsi号 */
    @ApiModelProperty(name = "imsi号",notes = "")
    private String imsi ;
    /** iccid */
    @ApiModelProperty(name = "iccid",notes = "")
    private String iccid ;
    /** 激活时间 */
    @ApiModelProperty(name = "激活时间",notes = "")
    private Date activeTime ;
    /** 服务时间 */
    @ApiModelProperty(name = "服务时间",notes = "")
    private Date serviceTime ;
    /** 平台时间 */
    @ApiModelProperty(name = "平台时间",notes = "")
    private Date platformTime ;
    /** 备注 */
    @ApiModelProperty(name = "备注",notes = "")
    private String remark ;
    /** 服务状态 */
    @ApiModelProperty(name = "服务状态",notes = "")
    private Integer serviceState ;
    /** 创建时间 */
    @ApiModelProperty(name = "创建时间",notes = "")
    private Date createTime ;
    /** 更新时间 */
    @ApiModelProperty(name = "更新时间",notes = "")
    private Date updateTime ;
    /** 是否删除 0否 1是 */
    @ApiModelProperty(name = "是否删除 0否 1是",notes = "")
    private Integer deleted;
}
