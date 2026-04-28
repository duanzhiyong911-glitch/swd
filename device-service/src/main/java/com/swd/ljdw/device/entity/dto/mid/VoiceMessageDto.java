package com.swd.ljdw.device.entity.dto.mid;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/30 19:46
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VoiceMessageDto implements Serializable {

    private Long id;

    private Long fkId;

    private Long carId;

    private Integer fkIdType;

    /**
     * 设备名称
     */
    private String machineName;

    /**
     * 消息内容
     */
    private String msg;

    /**
     * 消息类型 1: 指令内容, 2: 执行回复, 3: 执行结果, 4: 录音文件, 5：5分钟约束检测
     */
    private Integer msgType;

    /**
     * 发送人  1:系统 2: 用户
     */
    private Integer sender;

    /**
     * 指令流水号
     */
    private String serNO;

    /**
     * 录音文件编号
     */
    private String voiceId;




    /**
     * 0：未发送 1：已失效 2：已下发 3：执行成功 4：执行失败 5：已发送无应答
     */
    private Integer state;

    /**
     * 是否已读 0 未读 1 已读
     */
    private Integer readFlag;

    private String createTime;

    private String updateTime;

    private String imei;

    /**
     * 录音类型 0 手动录音， 1: 开启自动录音，  2： 关闭自动录音
     * @author: saiuna
     * @Date: 2020/11/26  13:58
     */
    private Integer voiceType;

    /**
     * 非数据库字段 翻译展示
     * @author: saiuna
     * @Date: 2020/11/18  17:09
     */
    private String translation;

}
