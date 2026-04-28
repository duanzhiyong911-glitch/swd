package com.swd.ljdw.general.config.websocket;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.general.entity.websocket.WebSocketReq;
import com.swd.ljdw.general.entity.websocket.WebsocketClearDto;
import com.swd.ljdw.general.service.mq.MQProducer;
import com.swd.ljdw.general.service.websocket.AbstractWebsocketConnectionHanler;
import com.swd.ljdw.general.service.websocket.WebsocketConnectionHandlerFactory;
import com.swd.ljdw.general.util.websocket.WebSocketUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;


/**
 * WebSocket消息推送服务端
 * @author liduchang
 * Create by 2025/6/4 15:07
 */
@Slf4j
@Component
@ServerEndpoint("/websocket/{sceneType}/{carId}")
public class WebSocketServer implements ApplicationContextAware {

    private static ApplicationContext applicationContext;
    private static WebsocketConnectionHandlerFactory websocketConnectionHandlerFactory;
    private static MQProducer mqProducer;

    @PostConstruct
    public void init() {
        websocketConnectionHandlerFactory = applicationContext.getBean(WebsocketConnectionHandlerFactory.class);
        mqProducer = applicationContext.getBean(MQProducer.class);
    }


    @Override
    public void setApplicationContext(ApplicationContext context) throws BeansException {
        applicationContext = context;
    }

    @OnOpen
    public void onOpen(@PathParam("sceneType") Integer sceneType, @PathParam("carId") Long carId, Session session) {
        String queryString = session.getQueryString();
        WebSocketReq.WebSocketReqBuilder reqBuilder = WebSocketUtils.parseQueryString(queryString);
        WebSocketReq req = reqBuilder.sceneType(sceneType).carId(carId).build();
        log.info("websocket 开启连接sceneType：{}, sessionId:{}, carId:{}, token:{}" , sceneType, session.getId(), carId, req.getToken());
        if (StringUtils.isBlank(req.getToken())){
            throw new BaseException(ErrorTranslateCode.BAD_TOKEN);
        }
        AbstractWebsocketConnectionHanler handler = websocketConnectionHandlerFactory.getHandler(req.getSceneType());
        handler.handleOpenSession(req, session);
    }

    @OnClose
    public void onClose( @PathParam("sceneType") Integer sceneType, @PathParam("carId") Long carId,Session session) {
        String queryString = session.getQueryString();
        WebSocketReq.WebSocketReqBuilder reqBuilder = WebSocketUtils.parseQueryString(queryString);
        WebSocketReq req = reqBuilder.sceneType(sceneType).carId(carId).build();
        log.info("websocket 关闭连接sceneType：{}, sessionId:{}, carId:{}, token:{}" , sceneType, session.getId(), carId, req.getToken());
        if (StringUtils.isBlank(req.getToken())){
            throw new BaseException(ErrorTranslateCode.BAD_TOKEN);
        }
        AbstractWebsocketConnectionHanler handler = websocketConnectionHandlerFactory.getHandler(req.getSceneType());
        handler.handleCloseSession(req, session);
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        log.info("websocket 收到消息：{}, sessionId:{}" , message, session.getId());
    }

    @OnError
    public void onError(Session session, Throwable error) {
        log.error("websocket 出错了，sessionId:{}, 错误信息:{}", session.getId(), error.getStackTrace());
        WebsocketClearDto clearDto = new WebsocketClearDto(null,null,session.getId());
        mqProducer.send(RocketMQConstant.TOPIC_WEBSOCKET_CLEAR, JSON.toJSONString(clearDto));
    }

}
