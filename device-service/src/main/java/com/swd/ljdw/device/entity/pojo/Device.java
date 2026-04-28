package com.swd.ljdw.device.entity.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName Device
 * @Description 设备表
 * @Author wuyz
 * @Date 2023/6/13 11:44
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "设备表",description = "")
@TableName("device")
public class Device {
    /** 主键 */
    @ApiModelProperty(name = "主键",notes = "")
    @TableId(value = "id")
    private Long id ;
    /** c端用户id */
    @ApiModelProperty(name = "c端用户id",notes = "")
    @TableField(value = "userId")
    private Long userId ;
    /** 设备型号 */
    @ApiModelProperty(name = "设备型号",notes = "")
    @TableField(value = "machineType")
    private Integer machineType ;
    /** 设备名称 */
    @ApiModelProperty(name = "设备名称",notes = "")
    @TableField(value = "machineName")
    private String machineName ;
    /** 应用场景类型，1：手机、2：人员/宠物、3：牛羊、4：车载有线、5：车载无线 */
    @ApiModelProperty(name = "应用场景类型，1：手机、2：人员/宠物、3：牛羊、4：车载有线、5：车载无线",notes = "")
    @TableField(value = "sceneType")
    private Integer sceneType;
    /** imei，唯一 */
    @ApiModelProperty(name = "imei，唯一",notes = "")
    @TableField(value = "imei")
    private String imei ;
    /** sim卡号 */
    @ApiModelProperty(name = "sim卡号",notes = "")
    @TableField(value = "simNo")
    private String simNo ;
    /** imsi号 */
    @ApiModelProperty(name = "imsi号",notes = "")
    @TableField(value = "imsi")
    private String imsi ;
    /** iccid */
    @ApiModelProperty(name = "iccid",notes = "")
    @TableField(value = "iccid")
    private String iccid ;
    /** 激活时间 */
    @ApiModelProperty(name = "激活时间",notes = "")
    @TableField(value = "activeTime")
    private Date activeTime ;
    /** 服务时间 */
    @ApiModelProperty(name = "服务时间",notes = "")
    @TableField(value = "serviceTime")
    private Date serviceTime ;
    /** 平台时间 */
    @ApiModelProperty(name = "平台时间",notes = "")
    @TableField(value = "platformTime")
    private Date platformTime ;
    /** 备注 */
    @ApiModelProperty(name = "备注",notes = "")
    @TableField(value = "remark")
    private String remark ;
    /** 服务状态 */
    @ApiModelProperty(name = "服务状态",notes = "")
    @TableField(value = "serviceState")
    private Integer serviceState ;
    /** 创建时间 */
    @ApiModelProperty(name = "创建时间",notes = "")
    @TableField(value = "createTime")
    private Date createTime ;
    /** 更新时间 */
    @ApiModelProperty(name = "更新时间",notes = "")
    @TableField(value = "updateTime")
    private Date updateTime ;
    /** 是否删除 0否 1是 */
    @ApiModelProperty(name = "是否删除 0否 1是",notes = "")
    @TableField(value = "deleted",select = false)
    @TableLogic
    private Integer deleted;
}
