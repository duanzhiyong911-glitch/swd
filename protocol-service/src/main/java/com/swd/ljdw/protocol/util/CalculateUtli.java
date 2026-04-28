package com.swd.ljdw.protocol.util;

import com.alibaba.fastjson.JSON;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class CalculateUtli {

    /**
     *
     * @param totalItems 总数
     * @param itemsPerPage 分组数
     * @return 分组数量
     */
    public static int calculateTotalPages(int totalItems, int itemsPerPage) {
        if (itemsPerPage <= 0) {
            throw new IllegalArgumentException("Items per page must be greater than 0");
        }
        // 使用Math.ceil向上取整计算总页数
        return (int) Math.ceil((double) totalItems / itemsPerPage);
    }


    public static void main(String[] args) {

        String[] a = new String[12];

        a[0] = "1";
        a[1] = "2";
        a[2] = "3";
        a[3] = "4";
        a[4] = "5";
        a[5] = "6";
        a[6] = "7";
        a[7] = "8";
        a[8] = "9";
        a[9] = "10";
        a[10] = "11";
        a[11] = "12";

        Map<String, String> map = new HashMap<>();

        for (int i = 0; i < a.length; i += 2) {
            String[] group = Arrays.copyOfRange(a, i, Math.min(i + 2, a.length));
            map.put(String.valueOf(i/2), JSON.toJSONString(group));
        }

        // 打印map以验证结果
        for (Map.Entry<String, String> entry : map.entrySet()) {
            System.out.println("Key = " + entry.getKey() + ", Value = " + JSON.parseArray(entry.getValue()));
        }
    }
}
