package com.swd.ljdw.protocol.protoGT02.server.codec;

import com.swd.ljdw.protocol.pojo.Position;

import java.util.Arrays;
import java.util.function.BiFunction;

/**
 * @author LSY
 * @since 2021/12/17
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
    static int parseMultiDynamicData(String[] in, Position position, int countIndex, int dynamicDataStartIndex, BiFunction<String[], Position, Integer> biFunction) {
        int lbsCount = Integer.parseInt(in[countIndex]);
        if (lbsCount == 0) {
            return dynamicDataStartIndex;
        }
        int dataLength;
        for (int num = 0; num < lbsCount; num++) {
            String[] arr = Arrays.copyOfRange(in, dynamicDataStartIndex, in.length);
            dataLength = biFunction.apply(arr, position);
            dynamicDataStartIndex += dataLength;
        }
        return dynamicDataStartIndex;
    }
}
