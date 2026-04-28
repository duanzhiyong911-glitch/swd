package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.VoiceChunkEvent;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.Multimedia;
import com.swd.ljdw.protocol.pojo.Voice;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.VoiceActivatedRecordingData;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.DateTimeUtil;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class VoiceActivatedRecordingDataHandler extends AbstractCommHandler<VoiceActivatedRecordingData> {
    private static final String FILE_EXT_DELIMITER = ".";

    private static final String VOICE_CONTROL_DATA_MARK ="contrData_";
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private RedisService redisService;

    @Override
    protected Object process(ChannelHandlerContext ctx, VoiceActivatedRecordingData msg) throws Exception {
        //log.info(JSON.toJSONString(msg));

        redisService.add(RedisConstant.VOICE_RECORDING_KEY + msg.getImei(), RedisConstant.VOICE_RECORDING);
        String fileId = getFileName(msg);
        ctx.fireUserEventTriggered(new VoiceChunkEvent(transferToVoiceChunk(msg, fileId)));

        if (Objects.equals(msg.getPackNum(), msg.getSerialNumber())) {
            // 完成 触发上传minio
            mqProducer.sendVoiceChunkUploadFinishedMsg(transferToVoiceChunkUploadFinished(msg, fileId));
        }

        // 声控录音数据应答
        ByteBuf buffer = Unpooled.buffer(5);
        buffer.writeByte(BitOperator.integerTo1Byte(msg.getSerialNumber()))
                .writeBytes(BitOperator.integerTo4Bytes(msg.getRecordingNumber()));

        Channel channel = ctx.channel();
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.VOICE_ACTIVATED_RECORDING_RESP));
        channel.attr(PackageConstant.MSG_PROPERTIES_ATTR_KEY).set(Unpooled.copyShort(buffer.readableBytes()));

        return buffer;
    }

    private String getFileName(VoiceActivatedRecordingData msg) {
        return msg.getImei() + "_" + VOICE_CONTROL_DATA_MARK + msg.getRecordingNumber() + FILE_EXT_DELIMITER + Multimedia.MultimediaFormatEncoding.getExtByCode((short) 2);
    }

    private Voice transferToVoiceChunk(VoiceActivatedRecordingData msg, String fileId) {
        Voice voice = new Voice();
        // 文件名
        voice.setVoiceId(fileId);
        voice.setImei(msg.getImei());
        voice.setVoiceContent(msg.getRecordingData());
        // chunk从0开始，但此协议录音id从1开始，需适配
        voice.setVoiceSeqId(msg.getSerialNumber() - 1);
        voice.setPackageCount(msg.getPackNum());
        voice.setRecTime(DateTimeUtil.getUTCNowTime());
        return voice;
    }

    private Voice transferToVoiceChunkUploadFinished(VoiceActivatedRecordingData msg, String fileId) {
        Voice voice = new Voice();
        // 文件名
        voice.setVoiceId(fileId);
        voice.setImei(msg.getImei());
        voice.setState(0);
        voice.setRecTime(DateTimeUtil.getUTCNowTime());
        voice.setPackageCount(msg.getPackNum());
        return voice;
    }


}
