package com.swd.ljdw.function.pack.util;

import java.math.BigDecimal;

/**
 * @Description 校验工具类
 * @Author ZCone
 * @Since 2023/4/21 19:40
 */
public class VerifyUtil {

    /**
     * 计算实际销售价格
     * @param salePrice  销售价
     * @param discount  折扣
     * @return BigDecimal
     */
    public static BigDecimal calcActualPrice(BigDecimal salePrice, Integer discount) {
        BigDecimal disCount = new BigDecimal(discount);
        BigDecimal percent = new BigDecimal(100);
        return salePrice.multiply(disCount).divide(percent, 2, BigDecimal.ROUND_UP);
    }

}
