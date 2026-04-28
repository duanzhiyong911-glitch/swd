package com.swd.ljdw.protocol.protoGB32960.server.codec.parser;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoGB32960.entity.LocationData;
import com.swd.ljdw.protocol.protoGB32960.entity.RealTimeInfoMsg;
import com.swd.ljdw.protocol.util.BitOperator;

/**
 * 车辆位置数据解析器
 *
 * @author ch
 * @since 2025/9/10
 */
public class LocationDataParser extends MsgDecoderBase {
    /**
     * 信息体长度
     */
    public static final int INFO_BODY_LENGTH = 9;
    /**
     * 定位状态索引
     */
    private static final int LOCATION_STATUS_INDEX = 0;
    /**
     * 经度索引
     */
    private static final int LONGITUDE_INDEX = 1;
    /**
     * 纬度索引
     */
    private static final int LATITUDE_INDEX = 5;

    /**
     * 解析车辆位置数据并设置到消息对象中
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @param typeByImei 终端类型
     * @param msg        消息对象
     * @return 数据长度
     */
    public static int parseAndSet(byte[] data, int startIndex, Terminal typeByImei, RealTimeInfoMsg msg) {
        LocationData locationData = parse(data, startIndex, typeByImei);
        msg.setLocationData(locationData);
        return INFO_BODY_LENGTH;
    }

    /**
     * 解析车辆位置数据
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @return 车辆位置数据对象
     */
    public static LocationData parse(byte[] data, int startIndex, Terminal typeByImei) {
        LocationData locationData = new LocationData();
        // 定位状态
        int locationStatus = BitOperator.getBitAt(data[startIndex + LOCATION_STATUS_INDEX], 0);
        locationData.setLocationStatus(locationStatus);

        // 经度 (4字节, 1/1000000度)
        locationData.setLongitude(BitOperator.parseIntFromBytes(data, startIndex + LONGITUDE_INDEX, 4) / 1000000.0);

        // 纬度 (4字节, 1/1000000度)
        locationData.setLatitude(BitOperator.parseIntFromBytes(data, startIndex + LATITUDE_INDEX, 4) / 1000000.0);

        return locationData;
    }
}
