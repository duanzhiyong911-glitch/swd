package com.swd.ljdw.protocol.protoGB32960.common;

import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoGB32960.entity.RealTimeInfoMsg;

/**
 * 数据解析器接口
 * 
 * @author ch
 * @since 2025/9/10
 */
@FunctionalInterface
public interface DataParser {

    /**
     * 解析数据并设置到消息对象中
     * 
     * @param data       原始数据
     * @param startIndex 开始索引
     * @param typeByImei 终端类型
     * @param msg        消息对象
     * @return 数据长度
     */
    int parseAndSet(byte[] data, int startIndex, Terminal typeByImei, RealTimeInfoMsg msg);
}
