package com.swd.ljdw.protocol.common.channelHandler.event;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.event.MultimediaEvent;
import com.swd.ljdw.protocol.constant.CacheData;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.Multimedia;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoJT808OBD2.server.MsgProcessServiceImpl;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2021/12/21
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class MultimediaEventHandler extends ChannelInboundHandlerAdapter {
    @Autowired
    private MQProducer mQProducerService;
    @Autowired
    private RedisService redisService;

    @Autowired
    private SessionManageService sessionManageService;

    @Autowired
    private MQProducer mQProducer;

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {
        if (evt instanceof MultimediaEvent) {
            record(ctx, ((MultimediaEvent) evt).getMultimedia());
        }
        ctx.fireUserEventTriggered(evt);
    }

    private void record(ChannelHandlerContext ctx, Multimedia multimedia) {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        Integer serialNum = multimedia.getSerialNum();
        //设置缓存key，首包能从multimedia中获取其余包从multimediaCache获取
        String cacheKey = imei + Thread.currentThread().getId();
        Multimedia multimediaCache = CacheData.multimediaCache.get(cacheKey);
        if (serialNum == 1) {
            if (multimediaCache != null) {
                log.warn("imei=[{}],多媒体数据首包，删除顺序异常内容[{}]", imei, HexStringUtils.splitHexString(multimediaCache.getMultimediaContent()));
                CacheData.multimediaCache.remove(cacheKey);
            }
            multimediaCache = multimedia;
            CacheData.multimediaCache.put(cacheKey, multimediaCache);
        } else {
            if (serialNum <= multimediaCache.getSerialNum()) {
                log.warn("imei=[{}],多媒体数据包序号=[{}],数据包顺序异常[{}]大于[{}]", imei, serialNum, multimediaCache.getSerialNum(), serialNum);
            }
            multimediaCache.setSerialNum(serialNum);
            multimediaCache.setMultimediaContent(BitOperator.concatAll(multimediaCache.getMultimediaContent(), multimedia.getMultimediaContent()));
        }
        log.info("imei=[{}],总包数=[{}],多媒体数据包序号=[{}]", imei, multimediaCache.getTotalPackage(), serialNum);
        if (multimedia.getSerialNum().equals(multimedia.getTotalPackage())) {
            String key = RedisConstant.GATEWAY_PICTURE + imei + "." + multimediaCache.getMultimediaId();
            redisService.add(key, JSONObject.toJSONString(multimediaCache.getMultimediaContent()), RedisConstant.GATEWAY_PICTURE_TIMEOUT);
            Multimedia multimediaMq = new Multimedia();
            multimediaMq.setMultimediaId(multimediaCache.getMultimediaId());
            multimediaMq.setImei(imei);
            multimediaMq.setRecTime(multimediaCache.getRecTime());
            multimediaMq.setMultimediaType(multimediaCache.getMultimediaType());
            multimediaMq.setMultimediaFormatEncoding(multimediaCache.getMultimediaFormatEncoding());
            multimediaMq.setEventEncoding(multimediaCache.getEventEncoding());
            multimediaMq.setChannelId(multimediaCache.getChannelId());
            multimediaMq.setPosition(multimediaCache.getPosition());
            Session session = sessionManageService.getSessionByIMEI(imei);
            //String downFlowId = session.getCtx().channel().attr(MsgProcessServiceImpl.CAPTURE_DOWN_FLOW_ID_ATTR_KEY).get();;
            String downFlowId = redisService.get(MsgProcessServiceImpl.CAPTURE_DOWN_FLOW_ID + ":" + imei);
            String serNo = redisService.get(RedisConstant.Order + imei + "." + downFlowId);
            multimediaMq.setSerialNo(serNo);
            mQProducerService.sendPictureMsg(multimediaMq);
            CacheData.multimediaCache.remove(cacheKey);
        }
    }
}
