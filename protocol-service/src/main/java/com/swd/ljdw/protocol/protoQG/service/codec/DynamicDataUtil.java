package com.swd.ljdw.protocol.protoQG.service.codec;

import com.swd.ljdw.protocol.pojo.Position;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

import java.util.function.BiFunction;

/**
 * @author LSY
 * @since 2021/12/13
 */
public class DynamicDataUtil {
    /**
     * 解析动态数据
     * @param in 消息
     * @param position 定位消息
     * @param countIndex 数量信息下标
     * @param dynamicDataStartIndex 动态数据开始位置
     * @param biFunction 动态数据解析方法
     * @return 后续动态数据开始位置
     */
    static int parseMultiDynamicData(ByteBuf in, Position position, int countIndex, int dynamicDataStartIndex, BiFunction<ByteBuf, Position, Integer> biFunction) {
        byte lbsCount = in.getByte(countIndex);
        if (lbsCount == 0) {
            return dynamicDataStartIndex;
        }
        ByteBuf tempLbsBuf = Unpooled.buffer();
        int dataLength;
        for (int num = 0; num < lbsCount; num++) {
            in.getBytes(dynamicDataStartIndex,tempLbsBuf,0 , in.readableBytes() - dynamicDataStartIndex);
            dataLength = biFunction.apply(tempLbsBuf, position);
            dynamicDataStartIndex += dataLength;
            tempLbsBuf.clear();
        }
        return dynamicDataStartIndex;
    }
}
