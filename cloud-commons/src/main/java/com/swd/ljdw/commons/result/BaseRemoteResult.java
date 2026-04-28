package com.swd.ljdw.commons.result;

import com.alibaba.fastjson.JSONObject;

/**
 * @Description
 * @Author JohnCoding
 * @Since 2021-01-15 16:32:30
 */
public abstract class BaseRemoteResult {
    public String code;

    public String msg;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
