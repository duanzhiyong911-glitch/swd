package com.swd.ljdw.location.util;


import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;


@Slf4j
@Component
public class WeightCalculator {

    /**
     * 新版载重计算（包含截距项）
     *
     * @param x1_hdVoltageOne 标定点1电压值
     * @param y1_heavyDutyOne 标定点1载重值
     * @param x2_hdVoltageTwo 标定点2电压值
     * @param y2_heavyDutyTwo 标定点2载重值
     * @param x               当前电压值
     * @return 载重值（保留两位小数）
     */
    public Double calculateWeight(Double x1_hdVoltageOne, Double y1_heavyDutyOne,
                                  Double x2_hdVoltageTwo, Double y2_heavyDutyTwo,
                                  Double x, String imei) {
        // 参数有效性检查
        if (!isCalibrationValid(x1_hdVoltageOne, y1_heavyDutyOne, x2_hdVoltageTwo, y2_heavyDutyTwo)) {
            log.warn("设备imei:{},标定参数无效| x1_hdVoltageOne={}, y1_heavyDutyOne={}, x2_hdVoltageTwo={}, y2_heavyDutyTwo={}",
                    imei, x1_hdVoltageOne, y1_heavyDutyOne, x2_hdVoltageTwo, y2_heavyDutyTwo);
            return null;
        }

        // 计算斜率k（保留2位中间精度）
        BigDecimal k = BigDecimal.valueOf(y2_heavyDutyTwo - y1_heavyDutyOne)
                .divide(BigDecimal.valueOf(x2_hdVoltageTwo - x1_hdVoltageOne), 4, RoundingMode.HALF_UP);
        // 除数值（y1*x2 - y2*x1）
        BigDecimal divisorValue = BigDecimal.valueOf(y1_heavyDutyOne).multiply(BigDecimal.valueOf(x2_hdVoltageTwo))
                .subtract(BigDecimal.valueOf(y2_heavyDutyTwo).multiply(BigDecimal.valueOf(x1_hdVoltageOne)));
        // 被除数（x2 - x1）
        BigDecimal dividendValue = BigDecimal.valueOf(x2_hdVoltageTwo).subtract(BigDecimal.valueOf(x1_hdVoltageOne));

        // 计算截距b
        BigDecimal b = divisorValue.divide(dividendValue, 4, RoundingMode.HALF_UP);

        // 最终计算结果（y = kx + b）
        BigDecimal result = k.multiply(BigDecimal.valueOf(x)).add(b);

        // 保留两位小数（四舍五入）
        return result.setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * 增强参数校验（包含监控状态）
     */
    private boolean isCalibrationValid(Double x1, Double y1,
                                       Double x2, Double y2) {

        // 2. 参数非空检查
        if (x1 == null || y1 == null || x2 == null || y2 == null) {
            return false;
        }

        // 3. 电压差值阈值检查（避免除以接近0的值）
        if (Math.abs(x2 - x1) < 0.001) {
            return false;
        }

        // 4. 数值合理性检查
        if (x1 < 0 || x2 < 0 || y1 < 0 || y2 < 0) {
            return false;
        }

        return true;
    }

    // 测试用例
    public static void main(String[] args) {
        WeightCalculator calculator = new WeightCalculator();

        // 正常情况测试
        Double result1 = calculator.calculateWeight(884D, 2D, 1076D, 4D, 1730D, null);
        System.out.println("测试1结果: " + result1);
    }
}