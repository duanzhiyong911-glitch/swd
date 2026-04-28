package com.swd.ljdw.user.util;

import com.swd.ljdw.user.entity.pojo.PunchTimeRule;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

public class PunchTimeRuleUtils {

    /**
     * 获取打卡状态  状态, 0: 正常; 1: 早退; 2: 迟到; 默认 0
     * @param timeRules
     * @param punchTime
     * @return
     */
    public static int getPunchStatus(List<PunchTimeRule> timeRules, String punchTime){
        if (CollectionUtils.isEmpty(timeRules) || StringUtils.isBlank(punchTime)){
            return 0;
        }

        return 0;
    }
}
