package com.swd.ljdw.commons.enums;

import lombok.Getter;

/**
 * 蓝牙模块配对状态
 *
 * @author lrk
 * @date 2025/9/1
 */
@Getter
public enum BluetoothStatusType {

    MATCHING(1, "配对中"),
    MATCH_SUCCEED(2, "配对成功"),
    MATCH_FAILED(3, "配对失败");

    private Integer type;
    private String desc;

    BluetoothStatusType(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

}
