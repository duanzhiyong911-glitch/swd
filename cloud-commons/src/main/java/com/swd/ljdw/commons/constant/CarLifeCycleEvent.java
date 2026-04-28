package com.swd.ljdw.commons.constant;

import lombok.Getter;

/**
 * 设备生命周期
 * @author LSY
 * @since 2023/12/15
 */
@Getter
public enum CarLifeCycleEvent {
    /** 激活 */
    ACTIVE(RocketMQConstant.TAG_CAR_LIFE_CYCLE_ACTIVE),
    /** 删除 */
    DELETE(RocketMQConstant.TAG_CAR_LIFE_CYCLE_DELETE);

    private final String event;

    CarLifeCycleEvent(String event) {
        this.event = event;
    }
}
