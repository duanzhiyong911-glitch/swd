package com.swd.ljdw.function.pack.entity.pojo.voice;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description 录音日志
 * @Author ZCone
 * @Since 2023/6/13 9:59
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientVoiceLog {

    @ApiModelProperty("主键")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty("录音id")
    @TableField("voiceId")
    private String voiceId;

    @ApiModelProperty("imei号")
    @TableField("imei")
    private String imei;

    @ApiModelProperty("设备名称")
    @TableField("machineName")
    private String machineName;

    @ApiModelProperty("手机号")
    @TableField("phone")
    private String phone;

    @ApiModelProperty("录音生成时间，UTC")
    @TableField("recTime")
    private Date recTime;

    @ApiModelProperty("操作类型：1.删除")
    @TableField("operaType")
    private Integer operaType;

    @ApiModelProperty("操作人id")
    @TableField("operaUserId")
    private Long operaUserId;

    @ApiModelProperty("操作人昵称")
    @TableField("operaName")
    private String operaName;

    @ApiModelProperty("操作时间，UTC")
    @TableField("operaTime")
    private Date operaTime;

    @ApiModelProperty("创建时间，UTC")
    @TableField(value = "createTime", fill = FieldFill.INSERT)
    private Date createTime;

}
