package com.swd.ljdw.general.service.websocket;

import com.swd.ljdw.general.service.websocket.strategy.WebscoketConnectionAlarmMsgHandler;
import com.swd.ljdw.general.service.websocket.strategy.WebscoketConnectionDefaultHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WebsocketConnectionHandlerFactory {

    @Autowired
    private WebscoketConnectionAlarmMsgHandler webscoketConnectionAlarmMsgHandler;
    @Autowired
    private WebscoketConnectionDefaultHandler webscoketConnectionDefaultHandler;


    public AbstractWebsocketConnectionHanler getHandler(Integer sceneType){
        switch (sceneType){
            case 1:
                return webscoketConnectionAlarmMsgHandler;
            default:
                return webscoketConnectionDefaultHandler;
        }
    }
}
