package com.swd.ljdw.protocol.common.channelHandler.event;

import com.swd.ljdw.protocol.common.event.VoiceChunkEvent;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.Voice;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author LSY
 * @since 2023/1/13
 */
@Component
@ChannelHandler.Sharable
public class VoiceChunkEventHandler extends ChannelInboundHandlerAdapter {
    @Autowired
    private MQProducer mqProducerService;
    @Autowired
    private RedisService redisService;

    // 7天
    private static final Integer FILE_SET_CACHE_SECONDS = RedisConstant.ATTACH_FILE_UPLOAD_FLAG_INVALID_CACHE_SECONDS;

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {
        if (evt instanceof VoiceChunkEvent) {
            record(ctx, ((VoiceChunkEvent) evt).getVoice());
        }
        ctx.fireUserEventTriggered(evt);
    }

    private void record(ChannelHandlerContext ctx, Voice voice) {
        mqProducerService.sendVoiceChunkMsg(voice);

        String fileId = voice.getVoiceId();
        String chunkStr = Objects.toString(voice.getVoiceSeqId());
        String fileSetKey = RedisConstant.ATTACH_FILE_SET_KEY_PREFIX + fileId;
        try {
            redisService.sadd(fileSetKey, chunkStr);
        } finally {
            redisService.expire(fileSetKey, FILE_SET_CACHE_SECONDS);
        }
    }
}
