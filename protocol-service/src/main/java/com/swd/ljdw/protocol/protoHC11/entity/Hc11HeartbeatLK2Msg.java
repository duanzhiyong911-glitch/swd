package com.swd.ljdw.protocol.protoHC11.entity;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Hc11HeartbeatLK2Msg {
    /**
     * 步数
     */
    private String stepNumber;
    /**
     * 翻滚次数
     */
    private String rollCount;
    /**
     * 电量百分数
     */
    private String power;
    /**
     * ACC状态：1 表示ACC连接； 0表示ACC断开
     */
    private String accState;

    /**
     * 油路状态：1表示处于断油状态；0表示油路正常
     */
    private String oilCircuitState;

    /**
     * 充电状态
     * 外电状态：1表示处于外部电源连接状态；0表示外部电源断开状态
     */
    private String chargedState;

    /**
     * 设备id
     */
    private String deviceId;
}
