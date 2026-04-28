package com.swd.ljdw.commons.util;

import java.util.HashMap;
import java.util.Map;

/**
 * 返回分页时间
 *
 * @author: saiuna
 * @Date: 2020/11/13  17:40
 */
public class QueryPageUtil {


    /**
     * 获取分页 map
     * @author: saiuna
     * @Date: 2020/11/13  17:41
     */
    public static Map<String, Object> getQueryPage(int pageIndex, int pageSize) {
        Map<String, Object> map = new HashMap<>();
        int offset = pageSize * (pageIndex - 1);
        map.put("pageSize", pageSize);
        map.put("offset", offset);
        return map;
    }
    
}
