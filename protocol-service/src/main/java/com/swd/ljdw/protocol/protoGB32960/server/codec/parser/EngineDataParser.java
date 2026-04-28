package com.swd.ljdw.protocol.protoGB32960.server.codec.parser;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoGB32960.entity.EngineData;
import com.swd.ljdw.protocol.protoGB32960.entity.RealTimeInfoMsg;
import com.swd.ljdw.protocol.util.BitOperator;

/**
 * 发动机数据解析器
 *
 * @author ch
 * @since 2025/9/10
 */
public class EngineDataParser extends MsgDecoderBase {
    /**
     * 信息体长度
     */
    public static final int INFO_BODY_LENGTH = 5;
    /**
     * 发动机状态索引
     */
    private static final int ENGINE_STATUS_INDEX = 0;
    /**
     * 曲轴转速索引
     */
    private static final int CRANKSHAFT_SPEED_INDEX = 1;
    /**
     * 燃料消耗率索引
     */
    private static final int FUEL_CONSUMPTION_RATE_INDEX = 3;

    /**
     * 解析发动机数据并设置到消息对象中
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @param typeByImei 终端类型
     * @param msg        消息对象
     * @return 数据长度
     */
    public static int parseAndSet(byte[] data, int startIndex, Terminal typeByImei, RealTimeInfoMsg msg) {
        EngineData engineData = parse(data, startIndex, typeByImei);
        msg.setEngineData(engineData);
        return INFO_BODY_LENGTH;
    }

    /**
     * 解析发动机数据
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @return 发动机数据对象
     */
    public static EngineData parse(byte[] data, int startIndex, Terminal typeByImei) {
        EngineData engineData = new EngineData();

        // 发动机状态 (1字节)
        engineData.setEngineStatus(data[startIndex + ENGINE_STATUS_INDEX] & 0xFF);

        // 曲轴转速 (2字节, 1r/min)
        engineData.setCrankshaftSpeed(BitOperator.parseIntFromBytes(data, startIndex + CRANKSHAFT_SPEED_INDEX, 2));

        // 燃料消耗率 (2字节, 0.01L/100km)
        engineData.setFuelConsumptionRate(
                BitOperator.parseIntFromBytes(data, startIndex + FUEL_CONSUMPTION_RATE_INDEX, 2) * 0.01);

        return engineData;
    }
}
