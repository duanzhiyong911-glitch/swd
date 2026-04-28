package com.swd.ljdw.alarm.entity.dto.mid;

import com.alibaba.fastjson.annotation.JSONField;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PunchTimeRedisRule implements Comparable<PunchTimeRedisRule>{
    /**
     * imei
     */
    @JSONField(serialize = false)
    private String imei;
    /**
     * 开始时间
     */
    private String s;
    /**
     * 结束时间
     */
    private String e;

    @Override
    public int compareTo(PunchTimeRedisRule o) {
        Boolean result = DateTimeUtil.compare_date("2022-01-01 " + s, "2022-01-01" + o.getS());
        return result ? -1 : 1;
    }
}
