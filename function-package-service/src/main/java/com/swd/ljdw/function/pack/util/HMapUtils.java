package com.swd.ljdw.function.pack.util;

import java.util.HashMap;


/**
 * Map工具类
 * @author: saiuna
 * @Date: 2020/9/2  13:44
 */
public class HMapUtils extends HashMap<String, Object> {

    @Override
    public HMapUtils put(String key, Object value) {
        super.put(key, value);
        return this;
    }
}
