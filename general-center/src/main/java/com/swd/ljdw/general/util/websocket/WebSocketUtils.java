package com.swd.ljdw.general.util.websocket;

import cn.hutool.json.JSONUtil;
import com.swd.ljdw.general.config.websocket.WebSocketSessionHolder;
import com.swd.ljdw.general.constant.websocket.WebSocketMessageEnum;
import com.swd.ljdw.general.entity.websocket.WebSocketMessageDto;
import com.swd.ljdw.general.entity.websocket.WebSocketReq;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.websocket.Session;
import java.util.List;
import java.util.Map;


/**
 * WebSocket工具类
 * @author liduchang
 * Create by 2025/5/23 14:16
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class WebSocketUtils {

    /**
     * 会话管理
     */
    public static void addSession(Long entId, Session session, Map<String, Object> params, Integer sceneType){
        log.info("websocket 建立连接entId：{}, sessionId:{}, params:[{}]" , entId, session.getId(), params);
        WebSocketSessionHolder.addSession(entId, session, params, sceneType);
    }

    public static void removeSession(Long entId, Session session, Integer sceneType){
        log.info("websocket 关闭连接entId：{}, sessionId:{}" , entId, session.getId());
        //关闭连接时，将对应的客户端对象从Map集合中移除
        WebSocketSessionHolder.removeSession(entId, session, sceneType);
    }

    public static void removeSession(Long entId, Integer sceneType, String sessionId){
        log.info("websocket 关闭连接entId：{}, sceneType:{}, sessionId:{}" , entId, sceneType, sessionId);
        //关闭连接时，将对应的客户端对象从Map集合中移除
        WebSocketSessionHolder.removeSession(entId, sceneType, sessionId);
    }

    /**
     * 向指定的WebSocket会话发送消息
     *
     * @param entId 要发送消息的用户id
     * @param message    要发送的消息内容
     */
    public static void sendMessage(Long entId, String message) {
        log.info("websocket 发送消息，entId:[{}], 消息:[{}]", entId, message);
        if (!WebSocketSessionHolder.existSession(entId)){
            log.info("websocket 会话信息不在当前节点，entId:[{}], 消息:[{}]", entId, message);
            return;
        }
        List<Session> sessions = WebSocketSessionHolder.getSessions(entId);
        sessions.forEach(session -> sendMessage(session, message));
    }


    /**
     * 发布WebSocket订阅消息
     * @param webSocketMessageDto 要发布的WebSocket消息对象
     */
    public static void publishSubMessage(WebSocketMessageDto webSocketMessageDto) {
        // 当前服务内session,直接发送消息
        for (Long entId : webSocketMessageDto.getEntIds()) {
            if (WebSocketSessionHolder.existSession(entId)) {
                WebSocketUtils.sendMessage(entId, JSONUtil.toJsonStr(webSocketMessageDto.getMessage()));
            }
        }
    }

    /**
     * 向所有的WebSocket会话发布订阅的消息(群发)
     *
     * @param message 要发布的消息内容
     */
    public static void publishAll(String message) {
        WebSocketSessionHolder.getSessionsAllSession().forEach(session -> WebSocketUtils.sendMessage(session, message));
    }

    /**
     * 向指定的WebSocket会话发送Pong消息
     *
     * @param session 要发送Pong消息的WebSocket会话
     */
    public static void sendPongMessage(Session session) {
        sendMessage(session, WebSocketMessageEnum.HEALTH_CHECK_PONG.getCode());
    }

    /**
     * 向指定的WebSocket会话发送Pong消息
     *
     * @param session 要发送Pong消息的WebSocket会话
     */
    public static void sendPingMessage(Session session) {
        sendMessage(session, WebSocketMessageEnum.HEALTH_CHECK_PING.getCode());
    }

    /**
     * 向指定的WebSocket会话发送文本消息
     *
     * @param session WebSocket会话
     * @param message 要发送的文本消息内容
     */
    public static void sendMessage(Session session, String message) {
        if (session == null || !session.isOpen()) {
            log.warn("[send] sessionId:[{}]会话已经关闭", session.getId());
        } else {
            try {
                log.info("[send] sessionId({}) 发送消息({})", session.getId(), message);
                session.getAsyncRemote().sendText(message);
            } catch (Exception e) {
                log.error("[send] session({}) 发送消息({}) 异常", session, message, e);
            }
        }
    }

    public static WebSocketReq.WebSocketReqBuilder parseQueryString(String queryString) {
        log.info("websocket 解析查询字符串：{}", queryString);
        if (StringUtils.isBlank(queryString)) {
            return WebSocketReq.builder().token(null).carId(null).sceneType(null);
        }
        // 解析查询参数
        String token = null;
        Long carId = null;
        Integer sceneType = null;
        queryString = queryString.replace("?", "");
        String[] pairs = queryString.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2) {
                String key = keyValue[0];
                String value = keyValue[1];
                switch (key) {
                    case "token":
                        token = value;
                        break;
                    case "carId":
                        carId = Long.valueOf(value);
                        break;
                    case "sceneType":
                        sceneType = Integer.valueOf(value);
                        break;
                }
            }
        }
        return WebSocketReq.builder().token(token).carId(carId).sceneType(sceneType);
    }

}