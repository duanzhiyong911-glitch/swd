package com.swd.ljdw.function.pack.util;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;

import java.math.BigDecimal;

public class ChargeUtils {

    /**
     * 手续费计算公式
     * 应付金额 =（套餐销售价*销售折扣+0.3）/96.1%（最终结果保留2位小数，向上取整）
     * 手续费 = 应付金额-套餐销售价*销售折扣
     * */


//    public static BigDecimal getActPayAmount(BigDecimal packSalePrice,Integer disCount){
//        //转化bigdecimal
//        BigDecimal disCountDecimal = new BigDecimal(disCount);
//        //百分比转成小数
//        BigDecimal divide = disCountDecimal.divide(new BigDecimal(100));
//        //
//        BigDecimal add = packSalePrice.multiply(divide).add(new BigDecimal(0.3));
//
//        return add.divide(new BigDecimal(0.961),2,BigDecimal.ROUND_UP);
//
//    }

    public static BigDecimal getActPayAmount(BigDecimal amount){

        BigDecimal add = amount.add(new BigDecimal(0.3));

        return add.divide(new BigDecimal(0.961),2,BigDecimal.ROUND_UP);

    }


    public static BigDecimal getCharge(BigDecimal actPayAmount,BigDecimal amount){
        if (ObjectUtils.isNull(actPayAmount,amount)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        //手续费 = 应付金额-套餐销售价*销售折扣
        BigDecimal subtract = actPayAmount.subtract(amount);
        return subtract;
    }
}
