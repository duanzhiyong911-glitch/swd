package com.swd.ljdw.protocol.protoHC11.server.handler;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.VoiceChunkEvent;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.Multimedia;
import com.swd.ljdw.protocol.pojo.Voice;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11VoiceMsg;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11VoiceRespMsg;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class Hc11VoiceHandler extends AbstractCommHandler<Hc11VoiceMsg> {
    private static final String FILE_EXT_DELIMITER = ".";
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private RedisService redisService;

    @Override
    protected Object process(ChannelHandlerContext ctx, Hc11VoiceMsg msg) throws Exception {
        log.info("Hc11VoiceMsg：{}", JSON.toJSONString(msg));
        redisService.add(RedisConstant.VOICE_RECORDING_KEY + msg.getImei(), RedisConstant.VOICE_RECORDING);
        String fileId = getFileName(msg);
        ctx.fireUserEventTriggered(new VoiceChunkEvent(transferToVoiceChunk(msg, fileId)));
        if (Objects.equals(msg.getPacketSequence(), msg.getTotalPackages())) {
            // 完成 触发上传minio
            mqProducer.sendVoiceChunkUploadFinishedMsg(transferToVoiceChunkUploadFinished(msg, fileId));
        }
        return Hc11VoiceRespMsg.builder().packetSequence(msg.getPacketSequence()).build();
    }

    private Voice transferToVoiceChunk(Hc11VoiceMsg msg, String fileId) {
        Voice voice = new Voice();
        // 文件名
        voice.setVoiceId(fileId);
        voice.setImei(msg.getImei());
        voice.setVoiceContent(msg.getVoiceContent());
        // chunk从0开始，但此协议录音id从1开始，需适配
        voice.setVoiceSeqId(msg.getPacketSequence() - 1);
        voice.setPackageCount(msg.getTotalPackages());
        voice.setRecTime(DateTimeUtil.getUTCNowTime());
        return voice;
    }

    private String getFileName(Hc11VoiceMsg msg) {
        return msg.getImei()  + FILE_EXT_DELIMITER + Multimedia.MultimediaFormatEncoding.getExtByCode((short) 2);
    }

    private Voice transferToVoiceChunkUploadFinished(Hc11VoiceMsg msg, String fileId) {
        Voice voice = new Voice();
        // 文件名
        voice.setVoiceId(fileId);
        voice.setImei(msg.getImei());
        voice.setState(0);
        voice.setRecTime(DateTimeUtil.getUTCNowTime());
        voice.setPackageCount(msg.getTotalPackages());
        return voice;
    }
}
