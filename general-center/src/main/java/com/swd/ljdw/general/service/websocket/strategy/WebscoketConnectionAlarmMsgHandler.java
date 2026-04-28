package com.swd.ljdw.general.service.websocket.strategy;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.JwtUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.general.entity.websocket.WebSocketReq;
import com.swd.ljdw.general.entity.websocket.WebsocketClearDto;
import com.swd.ljdw.general.service.mq.MQProducer;
import com.swd.ljdw.general.service.websocket.AbstractWebsocketConnectionHanler;
import com.swd.ljdw.general.util.RedisUtils;
import com.swd.ljdw.general.util.websocket.WebSocketUtils;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.websocket.Session;
import java.util.Date;
import java.util.Map;

@Slf4j
@Component
public class WebscoketConnectionAlarmMsgHandler extends AbstractWebsocketConnectionHanler {

    public static final String FK_ID = "fkId";
    public static final String FK_TYPE = "fkType";

    @Autowired
    private MQProducer mqProducer;
    @Resource
    private RedisUtils redisUtils;

    @Override
    public void handleOpenSession(WebSocketReq req, Session session) {
        TokenUser tokenUser = parseToken(req.getToken());
        Map<String, Object> params = Maps.newHashMap();
        // fkIdType:  3.成员id 4.设备id
        Integer fkIdType = FkIdType.fromUserType(tokenUser.getUserType());
        if (UserUtils.singleDevice(tokenUser)){
            params.put(FK_ID, tokenUser.getUserId());
            params.put(FK_TYPE, fkIdType);
        } else {
            params.put(FK_ID, tokenUser.getUserId());
            params.put(FK_TYPE, fkIdType);
        }
        WebSocketUtils.addSession(tokenUser.getEntId(), session, params, req.getSceneType());
    }

    @Override
    public void handleCloseSession(WebSocketReq req, Session session) {
        TokenUser tokenUser = parseToken(req.getToken());
        WebsocketClearDto clearDto = new WebsocketClearDto(tokenUser.getEntId(), req.getSceneType(), session.getId());
        mqProducer.send(RocketMQConstant.TOPIC_WEBSOCKET_CLEAR, JSON.toJSONString(clearDto));
    }


    protected TokenUser parseToken(String jwt) {
        try {
            Claims claims = JwtUtil.parseJWT(jwt);
            String userInfo = claims.getSubject();
            TokenUser user = UserContextHolder.parseTokenUserFromUserInfo(userInfo);
            //过期jwt，则直接返回
            if(claims.getExpiration().compareTo(new Date()) < 0
                    || isInvalidateToken(RedisConstant.SAAS_INVALIDATE_TOKEN_KEY+user.getUserId(),claims.getIssuedAt().getTime())){
                log.error("token已过期。token=[{}]", jwt);
                new BaseException(ErrorTranslateCode.EXPIRE_TOKEN);
            }
            //将 jwt 中解析用户信息并设置到Header中
            return user;
        } catch (Exception e){
            log.error("jwt parse or set userInfo to attribute failed" + e);
            new BaseException(ErrorTranslateCode.BAD_TOKEN);
        }
        return null;
    }

    /**
     * 判断token是否失效
     *
     * @param key redis key
     * @param iatTime token 签发时间
     * @return true失效
     */
    public boolean isInvalidateToken(String key,long iatTime){
        if (!redisUtils.hasKey(key)){
            return false;
        }
        Object value = redisUtils.get(key);
        if (value instanceof String) {
            try {
                long storedTime = Long.parseLong((String) value);
                // 判断是否失效：操作时间大于签发时间
                return storedTime > iatTime;
            } catch (NumberFormatException e) {
                log.warn("redis存储的失效时间格式错误，key=" + key);
                return false;
            }
        } else {
            log.warn("redis存储的失效时间格式错误，key=" + key);
            return false;
        }
    }
}
