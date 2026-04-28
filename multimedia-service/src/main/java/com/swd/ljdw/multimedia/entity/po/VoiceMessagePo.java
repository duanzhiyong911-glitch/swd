package com.swd.ljdw.multimedia.entity.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * tVoiceMessage 录音指令记录
 * @author: saiuna
 * @Date: 2020/11/18  17:08
 */
@Data
@ApiModel("录音指令记录实体")
public class VoiceMessagePo implements Serializable {
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("归属id")
    private Long fkId;

    @ApiModelProperty("设备id")
    private Long carId;

    @ApiModelProperty("归属id类型")
    private Integer fkIdType;

    /**
     * 设备名称
     */
    @ApiModelProperty("设备名称")
    private String machineName;

    /**
     * 消息内容
     */
    @ApiModelProperty("消息内容")
    private String msg;

    /**
     * 消息类型 1: 指令内容, 2: 执行回复, 3: 执行结果, 4: 录音文件, 5：5分钟约束检测
     */
    @ApiModelProperty("消息类型 1: 指令内容, 2: 执行回复, 3: 执行结果, 4: 录音文件, 5：5分钟约束检测")
    private Integer msgType;

    /**
     * 发送人  1:系统 2: 用户
     */
    @ApiModelProperty("发送人  1:系统 2: 用户")
    private Integer sender;

    /**
     * 指令流水号
     */
    @ApiModelProperty("指令流水号")
    private String serNO;

    /**
     * 录音文件编号
     */
    @ApiModelProperty("录音文件编号")
    private String voiceId;

    /**
     * 0：未发送 1：已失效 2：已下发 3：执行成功 4：执行失败 5：已发送无应答
     */
    @ApiModelProperty("0：未发送 1：已失效 2：已下发 3：执行成功 4：执行失败 5：已发送无应答")
    private Integer state;

    /**
     * 是否已读 0 未读 1 已读
     */
    @ApiModelProperty("是否已读 0 未读 1 已读")
    private Integer readFlag;

    @ApiModelProperty("创建时间")
    private String createTime;

    @ApiModelProperty("更新时间")
    private String updateTime;

    @ApiModelProperty("imei")
    private String imei;

    /**
     * 录音类型 0 手动录音， 1: 开启自动录音，  2： 关闭自动录音
     * @author: saiuna
     * @Date: 2020/11/26  13:58
     */
    @ApiModelProperty("录音类型 0 手动录音， 1: 开启自动录音，  2： 关闭自动录音")
    private Integer voiceType;

    /**
     * 非数据库字段 翻译展示
     * @author: saiuna
     * @Date: 2020/11/18  17:09
     */
    @ApiModelProperty("非数据库字段 翻译展示")
    private String translation;

    @ApiModelProperty("指令唯一id")
    private String requestId;
}