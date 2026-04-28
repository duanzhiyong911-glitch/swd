package com.swd.ljdw.multimedia.util;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ByteUtil {
    public static byte[] getByteRange(byte[] data, int startIndex, int len) {
        byte[] tmp = new byte[len];
        System.arraycopy(data, startIndex, tmp, 0, len);
        return tmp;
    }


    public static int parseIntFromBytes(byte[] data, int startIndex, int length) {
        return parseIntFromBytes(data, startIndex, length, 0);
    }

    public static int parseIntFromBytes(byte[] data, int startIndex, int length, int defaultVal) {
        try {
            // 字节数大于4,从起始索引开始向后处理4个字节,其余超出部分丢弃
            final int len = length > 4 ? 4 : length;
            byte[] tmp = new byte[len];
            System.arraycopy(data, startIndex, tmp, 0, len);
            return BitOperator.byteToInteger(tmp);
        } catch (Exception e) {
            log.error("解析整数出错:{}", e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
