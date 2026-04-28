package com.swd.ljdw.function.pack.constant;

import java.util.Arrays;
import java.util.List;

/**
 * @author zcone
 */
public class HomePageOrderMatchConstant {

    public static final List<String> ORDER_MATCH_LIST = Arrays.asList("MODE,", "SZCS#FREQ=", "<SPBY*P:BYGPS*C:", "nmset,", "MODE,2,", "FREQ,", "TIMER,");

    public static Boolean orderMatch(String order) {
        Boolean flag = Boolean.FALSE;
        for (String orderMatch : ORDER_MATCH_LIST) {
            if (orderMatch.contains(order)) {
                flag = Boolean.TRUE;
            }
        }
        return flag;
    }

    public static Boolean orderMatchReverse(String orderValue) {
        Boolean flag = Boolean.FALSE;
        for (String orderMatch : ORDER_MATCH_LIST) {
            if (orderValue.contains(orderMatch)) {
                flag = Boolean.TRUE;
            }
        }
        return flag;
    }

}
