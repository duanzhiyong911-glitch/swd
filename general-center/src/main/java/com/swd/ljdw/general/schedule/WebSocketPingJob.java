package com.swd.ljdw.general.schedule;

import com.swd.ljdw.general.config.websocket.WebSocketSessionHolder;
import com.swd.ljdw.general.service.impl.AlarmUnReadMsgServiceImpl;
import com.swd.ljdw.general.util.websocket.WebSocketUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.websocket.Session;
import java.util.Iterator;
import java.util.Map;

/**
 * 告警未读消息推送定时任务
 */
@Slf4j
@Component
public class WebSocketPingJob {

    @Autowired
    private AlarmUnReadMsgServiceImpl alarmUnReadMsgService;

    @Scheduled(cron = "0/3 * * * * ?")
    public void execute() {
        long start = System.currentTimeMillis();
        Map<Long, Map<Integer, Map<Session, Map<String, Object>>>> sessionsAllOriginalSession = WebSocketSessionHolder.getSessionsAllOriginalSession();
        if (MapUtils.isEmpty(sessionsAllOriginalSession)){
            log.warn("[send ping] sessionsAllOriginalSession为空");
            return;
        }
        for (Long entId : sessionsAllOriginalSession.keySet()) {
            Map<Integer, Map<Session, Map<String, Object>>> sceneTypeSessionMap = sessionsAllOriginalSession.get(entId);
            if (MapUtils.isEmpty(sceneTypeSessionMap)){
                log.warn("[send ping] sceneTypeSessionMap为空");
                continue;
            }
            for (Integer sceneType : sceneTypeSessionMap.keySet()) {
                Map<Session, Map<String, Object>> sessionMap = sceneTypeSessionMap.get(sceneType);
                if (MapUtils.isEmpty(sessionMap)){
                    log.warn("[send ping] sessionMap为空, entId:{} sceneType:{}", entId, sceneType);
                    continue;
                }
                Iterator<Session> iterator = sessionMap.keySet().iterator();
                while (iterator.hasNext()) {
                    Session session = iterator.next();
                    if (session == null ||!session.isOpen()){
                        log.warn("[send ping] sessionId:[{}]会话已经关闭, entId:{} sceneType:{}, size:{}", session.getId(), entId, sceneType, sessionMap.size());
                        iterator.remove();
                        continue;
                    }
                    log.info("[send ping] session开始发送ping消息 entId:[{}] sceneType:[{}] sessionId:[{}] param:[{}], size:{}", entId, sceneType, session.getId(), sessionMap.get(session), sessionMap.size());
                    WebSocketUtils.sendPingMessage(session);
                }
            }
        }
        log.info("WebSocketPingJob！ 耗时：{}ms", System.currentTimeMillis()-start);
    }

}
