package com.swd.ljdw.protocol.protoGB32960.server.codec.parser;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoGB32960.common.DataParser;
import com.swd.ljdw.protocol.protoGB32960.entity.RealTimeInfoMsg;
import com.swd.ljdw.protocol.util.BitOperator;

import java.util.HashMap;
import java.util.Map;

import static com.swd.ljdw.protocol.protoGB32960.common.PackageConstant.*;

/**
 * 实时信息上报消息解析器
 *
 * @author ch
 * @since 2025/9/10
 */
public class RealTimeInfoParser extends MsgDecoderBase {

    /**
     * 数据采集时间索引
     */
    private static final int DATA_TIME_INDEX = 0;
    /**
     * 数据采集时间长度
     */
    private static final int DATA_TIME_LENGTH = 6;

    /**
     * 信息类型标志索引
     */
    private static final int DATA_TYPE_INDEX = DATA_TIME_INDEX + DATA_TIME_LENGTH;
    /**
     * 信息类型标志长度
     */
    private static final int DATA_TYPE_LENGTH = 1;

    /**
     * 数据类型解析器映射表
     */
    private static final Map<Integer, DataParser> DATA_TYPE_PARSER_MAP = new HashMap<>();

    static {
        // 整车数据
        DATA_TYPE_PARSER_MAP.put(DATA_TYPE_VEHICLE, VehicleDataParser::parseAndSet);

        // 驱动电机数据
        DATA_TYPE_PARSER_MAP.put(DATA_TYPE_MOTOR, MotorDataParser::parseAndSet);

        // 燃料电池数据
        DATA_TYPE_PARSER_MAP.put(DATA_TYPE_FUEL_CELL, FuelCellDataParser::parseAndSet);

        // 发动机数据
        DATA_TYPE_PARSER_MAP.put(DATA_TYPE_ENGINE, EngineDataParser::parseAndSet);

        // 车辆位置数据
        DATA_TYPE_PARSER_MAP.put(DATA_TYPE_LOCATION, LocationDataParser::parseAndSet);

        // 极值数据
        DATA_TYPE_PARSER_MAP.put(DATA_TYPE_EXTREME, ExtremeDataParser::parseAndSet);

        // 报警数据
        DATA_TYPE_PARSER_MAP.put(DATA_TYPE_ALARM, AlarmDataParser::parseAndSet);
    }

    public static RealTimeInfoMsg parse(byte[] data, Terminal typeByImei) {

        RealTimeInfoMsg msg = new RealTimeInfoMsg();
        msg.setDataCollectionTime(parseTimeFromBytes(data, DATA_TIME_INDEX));

        int index = DATA_TYPE_INDEX;

        // 解析各个数据单元
        while (index < data.length) {

            int dataType = BitOperator.oneByteToInteger(data[index]);
            index += DATA_TYPE_LENGTH;

            // 使用函数映射表获取解析器
            DataParser parser = DATA_TYPE_PARSER_MAP.get(dataType);

            if (parser != null) {
                // 解析数据并设置到消息对象，同时获取数据长度
                int dataLength = parser.parseAndSet(data, index, typeByImei, msg);
                index += dataLength;
            } else {
                // 未知数据类型，跳过
                break;
            }
        }

        return msg;
    }

}