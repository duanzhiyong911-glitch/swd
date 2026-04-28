package com.swd.ljdw.protocol.protoTianqi.common;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoTianqi.entity.ContentData;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.PositionUtil;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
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
        // 消息id长度
        int msgIdLen = getMsgIdLen(in);
        // 消息体长度索引
        int contentLengthIndex = PackageConstant.MSG_ID_INDEX + msgIdLen;
        // 消息体长度
        int contentLen = getContentLen(in, contentLengthIndex);

        int contentIndex = contentLengthIndex + PackageConstant.CONTENT_LENGTH;
        // 直接从原始ByteBuf读取消息体数据到字节数组,从消息体实际开始位置读取
        byte[] contentData = new byte[contentLen];
        in.getBytes(contentIndex, contentData, 0, contentLen);
        return contentData;
    }

    /**
     * 获取content长度
     *
     * @param in
     * @param contentLengthIndex
     * @return
     */
    private static int getContentLen(ByteBuf in, int contentLengthIndex) {
        byte[] contentByteLenBytes = ByteBufUtil.getBytes(in, contentLengthIndex, PackageConstant.CONTENT_LENGTH);
        return BitOperator.byteToInteger(contentByteLenBytes);
    }

    /**
     * 获取卫星模组id
     *
     * @param in
     * @return
     */
    public static String getSatelliteId(ByteBuf in) {
        int len = getMsgIdLen(in);
        CharSequence msgIdStr = in.getCharSequence(PackageConstant.MSG_ID_INDEX, len, StandardCharsets.US_ASCII);
        String[] msgIdArr = msgIdStr.toString().split("_");
        String satelliteId = msgIdArr[0];
        return StringUtil.formatFixedLength(satelliteId,8);
    }

    /**
     * 获取消息id长度
     *
     * @param in
     * @return
     */
    private static int getMsgIdLen(ByteBuf in) {
        byte[] lenBytes = ByteBufUtil.getBytes(in, PackageConstant.MSG_ID_LEN_INDEX,
                PackageConstant.MSG_ID_LEN_LENGTH);
        int len = BitOperator.byteToInteger(lenBytes);
        return len;
    }

    /**
     * 生成响应结果
     *
     * @param cmdCode 命令码
     * @return 响应结果
     */
    public static ByteBuf generateResponseResults(int cmdCode) {
        int totalLen = 6;
        // 创建ByteBuf
        ByteBuf buffer = Unpooled.buffer(totalLen);
        // 写入总长度
        buffer.writeInt(totalLen);
        // 写入命令码（1字节）
        buffer.writeByte(cmdCode);
        // 写入结果（1字节）
        buffer.writeByte(0);
        return buffer;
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
//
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
