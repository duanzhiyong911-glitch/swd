package com.swd.ljdw.alarm.controller;

import com.swd.ljdw.alarm.mapper.core.UserCarAlarmSwitchMapper;
import com.swd.ljdw.alarm.mapper.core.UserMsgPushRuleMapper;
import com.swd.ljdw.alarm.service.RedisService;
import com.swd.ljdw.alarm.service.impl.UserCarAlarmSwitchServiceImpl;
import com.swd.ljdw.alarm.service.impl.UserMsgPushRuleServiceImpl;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author lrk
 * @date 2025/10/25
 */
@Slf4j
@RestController
@RequestMapping("backdoor")
public class BackdoorController {

    @Autowired
    private UserMsgPushRuleMapper userMsgPushRuleMapper;
    @Autowired
    private UserCarAlarmSwitchServiceImpl userCarAlarmSwitchService;
    @Autowired
    private UserCarAlarmSwitchMapper userCarAlarmSwitchMapper;
    @Autowired
    private UserMsgPushRuleServiceImpl userMsgPushRuleService;
    @Autowired
    private RedisService redisService;

    @GetMapping("/cleanUserCarAlarmSwitch")
    public JsonResult<Void> cleanUserCarAlarmSwitch(@RequestParam String startStr) {
        if (!StringUtils.equals(startStr, "start")) {
            return JsonResponseUtil.fail();
        }

        log.info("cleanUserCarAlarmSwitch>>>开始");
        int offset = 0;

        for (; ; ) {
            List<Long> fkIds = userMsgPushRuleMapper.pageListGeneratePushOpen(BatchLimitConstant.MAX_COUNT_500, offset);
            if (CollectionUtils.isEmpty(fkIds)) {
                break;
            }
            userCarAlarmSwitchMapper.updateIsPcOpenAndIsOpenByFkIds(fkIds);
            offset += BatchLimitConstant.MAX_COUNT_500;
            log.info("cleanUserCarAlarmSwitch>>>偏移量：[{}]", offset);
        }
        log.info("cleanUserCarAlarmSwitch>>>完成清洗isOpen和isPcOpen");

        log.info("cleanUserCarAlarmSwitch>>>开始清洗userCarAlarmSwitchs缓存");
        redisService.del(RedisConstant.REDIS_TABLE_USERCARALARM_INIT);
        userCarAlarmSwitchService.init();
        log.info("cleanUserCarAlarmSwitch>>>完成清洗userCarAlarmSwitchs缓存");

        log.info("cleanUserCarAlarmSwitch>>>开始清洗userCarAlarmSwitchs缓存");
        redisService.del(RedisConstant.REDIS_TABLE_USERMSG_PUSHRULES);
        userMsgPushRuleService.init();
        log.info("cleanUserCarAlarmSwitch>>>开始清洗userMsgPushRules缓存");

        log.info("cleanUserCarAlarmSwitch>>>执行完成");
        return JsonResponseUtil.succ();
    }

}
