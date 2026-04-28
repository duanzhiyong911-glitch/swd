package com.swd.ljdw.device.entity.po;

import lombok.Data;
import lombok.ToString;

/**
 * 指令日志
 *
 * @author Leon 2017年10月31日 下午5:40:23
 */
@Data
@ToString
public class OrderLog {
    /**
     * 流水号
     */
    private String serNO;
    /**
     * 归属id类型
     */
    private Integer fkIdType;
    /**
     * 归属id
     */
    private Long fkId;
    /**
     * 车辆id
     */
    private Long carId;
    /**
     * IMEI
     */
    private String imei;
    /**
     * 设备编号
     */
    private String machineName;
    /**
     * 车牌号
     */
    private String carNO;
    /**
     * 指令类型 （0查询指令；1设置指令；2控制指令；3.录音指令）
     */
    private String orderType;
    /**
     * 指令内容
     */
    private String orderValue;
    /**
     * 发送类型（0在线指令；1离线指令）
     */
    private Integer sendType;
    /**
     * 终端回复
     */
    private String response;
    /**
     * 0：发送失败 1：已失效 2：已下发 3：执行成功 4：执行失败 5：已发送无应答
     */
    private Integer state;
    /**
     * 发送时间
     */
    private String sendTime;
    /**
     * 回复时间
     */
    private String respTime;
    /**
     * 备注
     */
    private String remark;
    /**
     * 以键值对保存参数值k1=v1;k2=v2
     */
    private String paramKeyValue;
    /**
     * 逻辑删除 0 可用， 1： 逻辑删除
     */
    private Boolean deleteFlag;
    /**
     * 附件批次Id
     */
    private String attachmentBatchId;
    /**
     * 录音类型：-1.默认值 0.手动录音 1.开启自动录音 2.关闭自动录音
     */
    private Integer voiceType;
}
