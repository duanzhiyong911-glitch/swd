package com.swd.ljdw.user.util;

import com.swd.ljdw.commons.constant.QueryConstant;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.entity.pojo.User;

import java.util.Map;

/**
 * 分页查询工具 -- 不再使用Map来接参数了，悬崖勒马
 * @author: saiuna
 * @Date: 2020/11/26  10:34
 */
public class QueryUtil {
    /**
     * 获取分页基本信息
     * @param user  不为null则赋值userId 和 userType
     * @param isTime 为true 则赋值时间区间
     * @author: saiuna
     * @Date: 2020/11/26  10:34
     */
    public static Map<String, Object> getPage(Map<String, Object> params, User user, boolean isTime) {
        //分页参数
        long pageSize = 20;
        long pageIndex = 1;
        long offest = 0;

        if (params.get(QueryConstant.PAGE_SIZE) != null) {
            pageSize = Long.parseLong((String) params.get(QueryConstant.PAGE_SIZE));
            pageSize = pageSize > 0 ? pageSize : 20;
        }
        if (params.get(QueryConstant.PAGE_INDEX) != null) {
            pageIndex = Long.parseLong((String) params.get(QueryConstant.PAGE_INDEX));
            pageIndex = pageIndex > 0 ? pageIndex : 1;
        }

        if (isTime) {
            //获取校正后的时间
            String startTime = (String) params.get(QueryConstant.START_TIME);
            if (StringUtil.isNotBlank(startTime)) {
                params.put(QueryConstant.START_TIME, DateTimeUtil.getCorrectTime(startTime));
            }
            String endTime = (String) params.get(QueryConstant.END_TIME);
            if (StringUtil.isNotBlank(endTime)) {
                params.put(QueryConstant.END_TIME, DateTimeUtil.getCorrectTime(endTime));
            }
        }

        if (user != null) {
            params.put(QueryConstant.USER_ID, user.getUserId() == null ? null : user.getUserId());
            params.put(QueryConstant.USER_TYPE, user.getUserType() == null ? null : user.getUserType());
        }

        offest = (pageIndex - 1) * pageSize;
        //分页参数
        params.put(QueryConstant.PAGE_INDEX, pageIndex);
        params.put(QueryConstant.PAGE_SIZE, pageSize);
        params.put(QueryConstant.PAGE_OFFSET, offest);
        params.entrySet().removeIf(entry ->  StringUtil.isBlank(entry.getValue().toString()));
        return params;
    }

    /**
     * 获取分页基本信息 仅分页信息 pageIndex 10, pageSize 20
     * @author: saiuna
     * @Date: 2020/12/14  14:33
     */
    public static Map<String, Object> getPage(Map<String, Object> params) {
       return getPage(params, null, false);
    }

    /**
     * 获取分页基本信息 + 时间范围（startTime， endTime）
     * @author: saiuna
     * @Date: 2020/12/14  14:33
     */
    public static Map<String, Object> getPage(Map<String, Object> params, boolean isTime) {
        return getPage(params, null, isTime);
    }

    /**
     * 获取分页基本信息  +  userId 及 userType
     * @author: saiuna
     * @Date: 2020/12/14  14:33
     */
    public static Map<String, Object> getPage(Map<String, Object> params, User user) {
        return getPage(params, user, false);
    }


    public static void setPage(JsonResult result, Map<String, Object> param, Integer total) {
        result.setTotal(total);
        result.setPageIndex(Integer.valueOf(param.get(QueryConstant.PAGE_INDEX).toString()));
        result.setPageSize(Integer.valueOf(param.get(QueryConstant.PAGE_SIZE).toString()));
    }

}