package com.swd.ljdw.commons.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * @author LSY
 * @since 2025/7/8
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class VoltageUtils {
    public static final BigDecimal MV_TO_V_DIVIDE = new BigDecimal("1000");
    public static final Integer SCALE = 2;

    public static BigDecimal mv2v(BigDecimal voltage) {
        return Objects.isNull(voltage) ? null : voltage.divide(MV_TO_V_DIVIDE, SCALE, RoundingMode.HALF_UP);
    }
}
