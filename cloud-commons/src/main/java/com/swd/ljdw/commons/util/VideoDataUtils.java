package com.swd.ljdw.commons.util;

import com.swd.ljdw.commons.constant.DataSizeConstant;
import org.apache.commons.lang.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 *
 * 视频设备流量工具类
 *
 * @author lrk
 * @date 2025/4/28
 */
public class VideoDataUtils {

    public static String generateDetailId(Long carId, Integer detailType, Integer channelNum, long timestamp) {
        return String.join("#",
                carId.toString(),
                detailType.toString(),
                Objects.isNull(channelNum) ? StringUtils.EMPTY : channelNum.toString(),
                String.valueOf(timestamp));
    }

    /**
     * 格式化数据大小：四舍五入
     *
     * @param size 字节数
     * @return 格式化后的字符串
     */
    public static String formatDataSizeRound(long size) {
        long absSize = Math.abs(size);

        if (absSize >= DataSizeConstant.ONE_GB) {
            return String.format("%.2fG", size / (double) DataSizeConstant.ONE_GB);
        } else {
            return String.format("%.2fM", size / (double) DataSizeConstant.ONE_MB);
        }
    }

    /**
     * 格式化数据大小：截断2位后的小数
     *
     * @param size 字节数
     * @return 格式化后的字符串
     */
    public static String formatDataSize(long size) {
        long absSize = Math.abs(size);

        double value = size / (double) (absSize >= DataSizeConstant.ONE_GB
                ? DataSizeConstant.ONE_GB
                : DataSizeConstant.ONE_MB);

        BigDecimal bd = new BigDecimal(value);
        bd = bd.setScale(2, RoundingMode.DOWN);
        if (absSize >= DataSizeConstant.ONE_GB) {
            return bd + "G";
        } else {
            return bd + "M";
        }
    }

}
