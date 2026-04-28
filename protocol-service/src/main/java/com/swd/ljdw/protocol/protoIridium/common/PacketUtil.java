package com.swd.ljdw.protocol.protoIridium.common;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoIridium.entity.ContentData;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.PositionUtil;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


/**
 * PacketUtil
 *
 * @author ch
 * @since 2025/1/15
 */
@Slf4j
public class PacketUtil {


    /**
     * 获取Content内容
     *
     * @return
     */
    public static byte[] getContentBody(ByteBuf in) {
        // 获取载荷数据长度
        byte[] contentByteLenBytes = ByteBufUtil.getBytes(in, IridiumConstant.MO_PAYLOAD_LENGTH_INDEX, IridiumConstant.MO_PAYLOAD_LENGTH_FIELD_SIZE);
        int payloadLen = BitOperator.byteToInteger(contentByteLenBytes);

        // 处理载荷异常情况
        if (payloadLen <= 0) {
            log.warn("getContentBody: payload length <= 0 (payloadLen={})", payloadLen);
            return new byte[0];
        }
        // 最大1960
        if (payloadLen > IridiumConstant.MO_PAYLOAD_MAX_LENGTH) {
            log.warn("getContentBody: payload length > max (payloadLen={}, max={})", payloadLen, IridiumConstant.MO_PAYLOAD_MAX_LENGTH);
            //cap payloadLen 到协议最大值和可用字节
            payloadLen = IridiumConstant.MO_PAYLOAD_MAX_LENGTH;
        }
        byte[] contentBytes = new byte[payloadLen];
        in.getBytes(IridiumConstant.MO_PAYLOAD_INDEX, contentBytes, 0, payloadLen);
        return contentBytes;
    }


    /**
     * 获取卫星模组id
     *
     * @param in
     * @return
     */
    public static String getSatelliteId(ByteBuf in) {
        // 获取卫星模组id
        CharSequence msgIdStr = in.getCharSequence(IridiumConstant.IMEI_INDEX, IridiumConstant.IMEI_LENGTH, StandardCharsets.US_ASCII);
        String satelliteId = msgIdStr.toString();
        return StringUtil.getNon0Str(satelliteId, 1);
    }

    /**
     * 获取定位信息
     *
     * @param msg
     * @param imei
     * @return
     */
    public static Position getPosition(ContentData msg, String imei) {
        Position position = new Position();
        position.setPointType(LocationEumDef.POINT_TYPE_UNKNOWN);
        position.setImei(imei);
        String dataCollectionTime = msg.getDataTime();
        LocalDateTime localDateTime = LocalDateTime.parse(dataCollectionTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

//        String utcDateTime = DateTimeUtil.convertUTC8StringToUTCString(dataCollectionTime);
        // PointDt utc时区
        position.setPointDt(dataCollectionTime);
        // longtime utc+8时区
        position.setLongTime(localDateTime.toInstant(PacketShare.UTC8).toEpochMilli());
        // 设置方向,默认0
        position.setDir(msg.getDirection());
        // 设置告警
        position.setAlarmSet(msg.getAlarmSet());
        // 设置状态
        position.setStatus(PositionUtil.statusSet2String(msg.getStatusSet()));
        // 设置扩展位
        position.setExDataMap(msg.getExDataMap());
        // 是否已定位
        position.setIsPointed(true);
        position.setPointType(LocationEumDef.POINT_TYPE_GPS);
        // 卫星通讯标记
        position.getExDataMap().put(PackageConstant.SATELLITE_MODULE_ID, msg.getSatelliteId());

        position.setLon(Double.valueOf(msg.getLongitude()));
        position.setLat(Double.valueOf(msg.getLatitude()));
        position.setSpeed(Double.valueOf(msg.getSpeed()).intValue());
        return position;
    }


}
