package com.swd.ljdw.commons.constant;

import lombok.Data;

/**
 * @author xJh
 * @date 2025/11/19
 * tdengine列类型枚举
 **/
public enum TdengineColumnType {

    /**
     * 里程统计
     */
    MILLAGE(1),
    /**
     * 行程统计
     */
    DISTANCE(2);

    private Integer type;

    public Integer getType() {
        return type;
    }

    TdengineColumnType(Integer type) {
        this.type = type;
    }
}
