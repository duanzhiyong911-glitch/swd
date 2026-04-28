package com.swd.ljdw.general.config.websocket;

import com.google.api.client.util.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.general.util.websocket.WebSocketUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;

import javax.websocket.Session;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 保存当前所有在线的会话信息
 * @author liduchang
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class WebSocketSessionHolder {

    private static final Map<Long /**entId**/, Map<Integer/**sceneType**/, Map<Session, Map<String, Object>>>> USER_SESSION_MAP = new ConcurrentHashMap<>();

    /**
     * 将WebSocket会话添加到用户会话Map中
     *
     * @param entId 会话键，用于检索会话
     * @param session    要添加的WebSocket会话
     */
    public static void addSession(Long entId, Session session, Map<String, Object> params, Integer sceneType) {
//        removeNotOpenSession(entId);
//        synchronized (USER_SESSION_MAP) {
            Map<Integer/**sceneType**/, Map<Session, Map<String, Object>>> sceneSessionMapHashMap = null;
            if (USER_SESSION_MAP.containsKey(entId)) {
                sceneSessionMapHashMap = USER_SESSION_MAP.get(entId);
                Map<Session, Map<String, Object>> sessionParamMap = sceneSessionMapHashMap.get(sceneType);
                if (MapUtils.isEmpty(sessionParamMap)){
                    sessionParamMap = Maps.newHashMap();
                    sessionParamMap.put(session, params);
                } else {
                    sessionParamMap.put(session, params);
                }
                sceneSessionMapHashMap.put(sceneType, sessionParamMap);
            } else {
                sceneSessionMapHashMap = Maps.newHashMap();
                Map<Session, Map<String, Object>> sessionParamHashMap = Maps.newHashMap();
                sessionParamHashMap.put(session, params);
                sceneSessionMapHashMap.put(sceneType, sessionParamHashMap);
            }
            WebSocketUtils.sendMessage(session, session.getId());
            USER_SESSION_MAP.put(entId, sceneSessionMapHashMap);
//        }
    }

    /**
     * 将WebSocket会话添加到用户会话Map中
     *
     * @param entId 会话键，用于检索会话
     * @param session    要添加的WebSocket会话
     */
    public static void removeSession(Long entId, Session session, Integer sceneType) {
        removeNotOpenSession(entId);
//        synchronized (USER_SESSION_MAP) {
            Map<Integer/**sceneType**/, Map<Session, Map<String, Object>>> sceneTypeSessionMap = USER_SESSION_MAP.get(entId);
            if (MapUtils.isNotEmpty(sceneTypeSessionMap)) {
                Map<Session, Map<String, Object>> sessionMapMap = sceneTypeSessionMap.get(sceneType);
                for (Session oldSession : sessionMapMap.keySet()) {
                    if (oldSession.getId().equals(session.getId())){
                        sessionMapMap.remove(oldSession);
                    }
                }
                sceneTypeSessionMap.put(sceneType, sessionMapMap);
            }
            USER_SESSION_MAP.put(entId, sceneTypeSessionMap);
//        }
    }

    /**
     * 将WebSocket会话添加到用户会话Map中
     *
     * @param entId 会话键，用于检索会话
     * @param sessionId   要添加的WebSocket会话
     */
    public static void removeSession(Long entId, Integer sceneType, String sessionId) {
        if (StringUtils.isBlank(sessionId)){
            log.warn("websocket sessionId is null");
            return;
        }
//        synchronized (USER_SESSION_MAP) {
           removeBySessionId(sessionId);
//        }
    }

    private static void removeBySessionId(String sessionId) {
        for (Long entId : USER_SESSION_MAP.keySet()) {
            Map<Integer, Map<Session, Map<String, Object>>> sceneTypeSessionMap = USER_SESSION_MAP.get(entId);
            if (MapUtils.isNotEmpty(sceneTypeSessionMap)){
                for (Integer sceneType : sceneTypeSessionMap.keySet()) {
                    Map<Session, Map<String, Object>> sessionMapMap = sceneTypeSessionMap.get(sceneType);
                    if (MapUtils.isNotEmpty(sessionMapMap)) {
                        // 使用迭代器安全地移除元素
                        Iterator<Session> iterator = sessionMapMap.keySet().iterator();
                        while (iterator.hasNext()) {
                            Session session = iterator.next();
                            if (session.getId().equals(sessionId)){
                                iterator.remove(); // 使用迭代器移除
                                log.info("websocket 移除session sessionId：{}", sessionId);
                            }
                        }
                    }
                    log.info("websocket 剩余会话 entId：{}, sceneType:{}, size:{}, sessionId：{}", entId, sceneType, sessionMapMap.size(), sessionId);
                }
            }
        }
    }

    /**
     * 从用户会话Map中移除指定会话键对应的WebSocket会话
     *
     * @param entId 要移除的会话键
     */
    public static void removeNotOpenSession(Long entId) {
        Map<Integer/**secenType**/, Map<Session, Map<String, Object>>> sceneTypeSessionMap = USER_SESSION_MAP.get(entId);
        if (MapUtils.isEmpty(sceneTypeSessionMap)){
            return;
        }
        for (Integer secneType : sceneTypeSessionMap.keySet()) {
            Map<Session, Map<String, Object>> sessionMapMap = sceneTypeSessionMap.get(secneType);
            if (MapUtils.isEmpty(sessionMapMap)){
                continue;
            }
            // 使用迭代器安全地移除元素
            Iterator<Session> iterator = sessionMapMap.keySet().iterator();
            while (iterator.hasNext()) {
                Session session = iterator.next();
                if (!session.isOpen()){
                    log.warn("websocket session is close entId:[{}], sessionId:[{}],isOpen:[{}]", entId, session.getId(), session.isOpen());
                    try {
                        session.close();
                    } catch (Exception e) {
                        log.warn("Failed to close websocket session: {}", session.getId(), e);
                    }
                    iterator.remove(); // 使用迭代器移除，避免ConcurrentModificationException
                }
            }
        }
    }

    /**
     * 根据会话键从用户会话Map中获取WebSocket会话
     *
     * @param entId 要获取的会话键
     * @return 与给定会话键对应的WebSocket会话，如果不存在则返回null
     */
    public static List<Session> getSessions(Long entId) {
        removeNotOpenSession(entId);
        Map<Integer/**sceneType**/, Map<Session, Map<String, Object>>> sceneTypeSessionMap = USER_SESSION_MAP.get(entId);
        if (MapUtils.isEmpty(sceneTypeSessionMap)){
            return Lists.newArrayList();
        }
        // sceenType
        List<Session> sessionList = Lists.newArrayList();
        for (Integer sceenType : sceneTypeSessionMap.keySet()) {
            Map<Session, Map<String, Object>> sessionMap = sceneTypeSessionMap.get(sceenType);
            sessionList.addAll(new ArrayList<>(sessionMap.keySet()));
        }
        return sessionList;
    }

    /**
     * 获取存储在用户会话Map中所有WebSocket会话的会话键集合
     *
     * @return 所有WebSocket会话的会话键集合
     */
    public static Set<Long> getSessionsAllSessionKeys() {
        return USER_SESSION_MAP.keySet();
    }

    public static List<Session> getSessionsAllSession() {
        List<Session> allSession = Lists.newArrayList();
        for (Long entId : USER_SESSION_MAP.keySet()) {
            Map<Integer/**sceneType**/, Map<Session, Map<String, Object>>> sceneTypeSessionMap = USER_SESSION_MAP.get(entId);
            if (MapUtils.isNotEmpty(sceneTypeSessionMap)){
                for (Integer sceneType : sceneTypeSessionMap.keySet()) {
                    Map<Session, Map<String, Object>> sessionMapMap = sceneTypeSessionMap.get(sceneType);
                    allSession.addAll(new ArrayList<>(sessionMapMap.keySet()));
                }
            }
        }
        return allSession;
    }

    public static Map<Long /**entId**/, Map<Integer/**sceneType**/, Map<Session, Map<String, Object>>>> getSessionsAllOriginalSession() {
        return USER_SESSION_MAP;
    }


    /**
     * 检查给定的会话键是否存在于用户会话Map中
     *
     * @param entId 要检查的会话键
     * @return 如果存在对应的会话键，则返回true；否则返回false
     */
    public static Boolean existSession(Long entId) {
        removeNotOpenSession(entId);
        return USER_SESSION_MAP.containsKey(entId);
    }
}
