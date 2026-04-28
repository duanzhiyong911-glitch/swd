package com.swd.ljdw.general.service.websocket;

import com.swd.ljdw.general.entity.websocket.WebSocketReq;
import lombok.extern.slf4j.Slf4j;
import javax.websocket.Session;

@Slf4j
public abstract class AbstractWebsocketConnectionHanler {


    public abstract void handleOpenSession(WebSocketReq req, Session session);
    public abstract void handleCloseSession(WebSocketReq req, Session session);


}
