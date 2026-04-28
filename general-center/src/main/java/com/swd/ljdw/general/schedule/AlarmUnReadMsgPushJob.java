package com.swd.ljdw.general.schedule;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.general.entity.po.LanguageTrans;
import com.swd.ljdw.general.service.LanguageTransService;
import com.swd.ljdw.general.service.impl.AlarmUnReadMsgServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 告警未读消息推送定时任务
 */
@Slf4j
@Component
public class AlarmUnReadMsgPushJob {

    @Autowired
    private AlarmUnReadMsgServiceImpl alarmUnReadMsgService;

    @Scheduled(cron = "0/10 * * * * ?")
    public void execute() {
        long start = System.currentTimeMillis();
        alarmUnReadMsgService.pushAlarmUnReadMsg();
        log.info("AlarmUnReadMsgPushJob！ 耗时：{}ms", System.currentTimeMillis()-start);
    }

}
