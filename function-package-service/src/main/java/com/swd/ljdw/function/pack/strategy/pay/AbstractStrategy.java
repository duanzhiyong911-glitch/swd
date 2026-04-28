package com.swd.ljdw.function.pack.strategy.pay;

import cn.hutool.core.util.IdUtil;

public interface AbstractStrategy {

    /**
     * 支付类型id
     *
     * @return
     */
    Integer getPayType();

    /**
     * 雪花算法
     *
     * @return the string
     */
    default Long snowflakeId() {
        return IdUtil.getSnowflake(0L, 0L).nextId();
    }
}
