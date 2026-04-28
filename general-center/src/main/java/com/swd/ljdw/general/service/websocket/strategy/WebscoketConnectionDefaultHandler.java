package com.swd.ljdw.general.service.websocket.strategy;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.AbbreviatedErrorType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.general.entity.websocket.WebSocketReq;
import com.swd.ljdw.general.service.websocket.AbstractWebsocketConnectionHanler;
import com.swd.ljdw.general.util.websocket.WebSocketUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.Session;

@Slf4j
@Component
public class WebscoketConnectionDefaultHandler extends AbstractWebsocketConnectionHanler {
    @Override
    public void handleOpenSession(WebSocketReq req, Session session) {
        throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
    }

    @Override
    public void handleCloseSession(WebSocketReq req, Session session) {
        throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
    }
}
