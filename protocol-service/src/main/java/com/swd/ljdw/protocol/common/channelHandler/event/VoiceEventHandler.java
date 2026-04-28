package com.swd.ljdw.protocol.common.channelHandler.event;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.event.VoiceEvent;
import com.swd.ljdw.protocol.constant.CacheData;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.Voice;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.HexStringUtils;
import com.swd.ljdw.protocol.util.StringUtil;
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
public class VoiceEventHandler extends ChannelInboundHandlerAdapter {
    @Autowired
    private MQProducer mQProducerService;
    @Autowired
    private RedisService redisService;

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {
        if (evt instanceof VoiceEvent) {
            record(ctx, ((VoiceEvent) evt).getVoice());
        }
        ctx.fireUserEventTriggered(evt);
    }

    private void record(ChannelHandlerContext ctx, Voice voice) {
        String imei = voice.getImei();
        int voiceSeqId = voice.getVoiceSeqId();
        Voice voiceCache = CacheData.voiceCache.get(imei);
        if(voiceSeqId==0) {
            if(voiceCache!=null) {
                log.warn("imei=[{}],录音数据首包，删除顺序异常内容=[{}]=",imei, HexStringUtils.splitHexString(voice.getVoiceContent()));
                CacheData.voiceCache.remove(imei);
            }
            voiceCache = voice;
            CacheData.voiceCache.put(imei, voiceCache);
        } else {
            if(voiceSeqId<voiceCache.getVoiceSeqId()) {
                log.warn("imei=[{}],录音ID=[{}],数据包顺序异常[{}]大于[{}]",imei,voice.getImei(),voiceSeqId,voiceCache.getVoiceSeqId());
            }
            voiceCache.setVoiceSeqId(voiceSeqId);
            voiceCache.setVoiceContent(BitOperator.concatAll(voiceCache.getVoiceContent(), voice.getVoiceContent()));
        }

        //log.info("imei=[{}],子包顺序=[{}],十六进制内容=[{}]",imei,voiceSeqId,HexStringUtils.splitHexString(voice.getVoiceContent()));
        if(voiceSeqId == voice.getPackageCount() - 1) {
            log.debug("imei=[{}],录音全部十六进制内容=[{}]", imei, HexStringUtils.splitHexString(BitOperator.concatAll(voiceCache.getVoiceContent())));
            String uuid = StringUtil.getUUID();
            String key = RedisConstant.GATEWAY_VOICE+voice.getImei()+"."+uuid;
            redisService.addVoice(key, JSONObject.toJSONString(voiceCache.getVoiceContent()), RedisConstant.GATEWAY_VOICE_TIMEOUT);
            Voice voiceMq = new Voice();
            voiceMq.setVoiceId(uuid);
            voiceMq.setImei(voice.getImei());
            voiceMq.setRecTime(DateTimeUtil.getUTCNowTime());
            voiceMq.setState(0);
            mQProducerService.sendVoiceMsg(voiceMq);
            CacheData.voiceCache.remove(imei);
        }
    }
}
