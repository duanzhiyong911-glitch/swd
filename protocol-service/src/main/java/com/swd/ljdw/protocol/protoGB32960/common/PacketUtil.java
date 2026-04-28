package com.swd.ljdw.protocol.protoGB32960.common;

import com.swd.ljdw.protocol.util.BitOperator;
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
     * 获取消息体开始下标
     *
     * @return 消息体开始下标
     */
    public static byte[] getMsgBody(ByteBuf in) {
        int msgBodyStartIndex = PackageConstant.DATA_UNIT_LENGTH_INDEX;
        byte[] msgBodyLengthBytes = ByteBufUtil.getBytes(in, msgBodyStartIndex,
                PackageConstant.DATA_UNIT_LENGTH_LENGTH);
        int msgBodyLength = BitOperator.byteToInteger(msgBodyLengthBytes);
        byte[] msgBodyData = new byte[msgBodyLength];

        // 直接从原始ByteBuf读取消息体数据到字节数组,从消息体实际开始位置读取
        in.getBytes(PackageConstant.DATA_UNIT_INDEX, msgBodyData, 0, msgBodyLength);
        return msgBodyData;
    }

    public static String getImei(ByteBuf in) {
        byte[] vinBytes = ByteBufUtil.getBytes(in, PackageConstant.UNIQUE_IDENTIFIER_INDEX,
                PackageConstant.UNIQUE_IDENTIFIER_LENGTH);
        // 将字节转换为ASCII字符串
        String vin = new String(vinBytes, StandardCharsets.US_ASCII);
        // 去除可能的前导零（根据实际需求选择是否启用）
        vin = vin.replaceFirst("^0+", "");
        return vin;
    }

    /**
     * 编码GB32960时间格式 (6字节)
     * 格式：YYMMDDHHMMSS (年月日时分秒)
     *
     * @return 6字节的时间编码
     */
    public static byte[] encodeTime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyMMddHHmmss");
        String timeStr = now.format(formatter);

        byte[] timeBytes = new byte[6];
        for (int i = 0; i < 6; i++) {
            int digit = Character.getNumericValue(timeStr.charAt(i * 2)) * 10 +
                    Character.getNumericValue(timeStr.charAt(i * 2 + 1));
            timeBytes[i] = (byte) digit;
        }
        return timeBytes;
    }


}
