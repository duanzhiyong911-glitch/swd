package com.swd.ljdw.commons.constant;

import lombok.Getter;

/**
 * ElasticJob 类型
 * @author ivanhuang
 */

@Getter
public enum JobStrategy {

    /**
     * 简单工作类
     */
    SIMPLE("simple"),
    /**
     * 数据流类
     */
    DATAFLOW("dataflow");

    private String value;

    JobStrategy(String value) {
        this.value = value;
    }

}
