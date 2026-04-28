package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.MultimediaEvent;
import com.swd.ljdw.protocol.common.event.VoiceChunkEvent;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.Multimedia;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.pojo.Voice;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.DateTimeUtil;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.Attribute;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/1/13
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class MultimediaUploadCommHandler extends AbstractCommHandler<Multimedia> {
    private static final String FILE_EXT_DELIMITER = ".";

    @Autowired
    private RedisService redisService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private TerminalService terminalService;

    @Override
    protected Object process(ChannelHandlerContext ctx, Multimedia multimedia) throws Exception {
        log.info(JSON.toJSONString(multimedia));

        if (!setMultimediaInfo(ctx, multimedia)) {
            log.error("首包数据丢失，丢弃多媒体数据，imei={}, 录音子包序号={}", multimedia.getImei(), multimedia.getSerialNum());
            return PacketUtil.getPlatformReplyCommBody(ctx, PackageConstant.PLATFORM_REPLY_COMM_FAIL);
        }

        String fileId = getFileName(multimedia);
        if (Multimedia.MultimediaType.matchByValue(multimedia.getMultimediaType(), Multimedia.MultimediaType.VOICE)) {
            redisService.add(RedisConstant.VOICE_RECORDING_KEY + multimedia.getImei(), RedisConstant.VOICE_RECORDING);
            ctx.fireUserEventTriggered(new VoiceChunkEvent(transferToVoiceChunk(multimedia, fileId)));
        } else if (Multimedia.MultimediaType.matchByValue(multimedia.getMultimediaType(), Multimedia.MultimediaType.PICTURE)) {
            //图片类型多媒体触发图片处理器
            ctx.fireUserEventTriggered(new MultimediaEvent(multimedia));
            return PacketUtil.getPlatformReplyCommBody(ctx, PackageConstant.PLATFORM_REPLY_COMM_SUCCESS);
        }

        Channel channel = ctx.channel();
        if (Objects.equals(multimedia.getTotalPackage(), multimedia.getSerialNum())) {
            // 最后一个包，标识可以进入补传阶段
            channel.attr(PackageConstant.IS_SUPPLEMENT_ATTR_KEY).set(true);
        }

        // 检查补传
        checkAndSupplement(ctx, multimedia, fileId);

        return PacketUtil.getPlatformReplyCommBody(ctx, PackageConstant.PLATFORM_REPLY_COMM_SUCCESS);
    }

    private static boolean setMultimediaInfo(ChannelHandlerContext ctx, Multimedia multimedia) {
        Attribute<Multimedia> multimediaAttribute = ctx.channel().attr(PackageConstant.MULTIMEDIA_ATTR_KEY);
        if (Objects.isNull(multimedia.getMultimediaId())) {
            Multimedia multimediaTemp = multimediaAttribute.get();
            if (Objects.isNull(multimediaTemp)) {
                return false;
            }
            multimedia.setMultimediaId(multimediaTemp.getMultimediaId());
            multimedia.setMultimediaType(multimediaTemp.getMultimediaType());
            multimedia.setMultimediaFormatEncoding(multimediaTemp.getMultimediaFormatEncoding());
            multimedia.setEventEncoding(multimediaTemp.getEventEncoding());
            multimedia.setChannelId(multimediaTemp.getChannelId());
        } else {
            Multimedia multimediaTemp = new Multimedia();
            multimediaTemp.setMultimediaId(multimedia.getMultimediaId());
            multimediaTemp.setMultimediaType(multimedia.getMultimediaType());
            multimediaTemp.setMultimediaFormatEncoding(multimedia.getMultimediaFormatEncoding());
            multimediaTemp.setEventEncoding(multimedia.getEventEncoding());
            multimediaTemp.setChannelId(multimedia.getChannelId());
            multimediaAttribute.set(multimediaTemp);
        }
        return true;
    }

    private void checkAndSupplement(ChannelHandlerContext ctx, Multimedia multimedia, String fileId) {
        List<Integer> supplementList = redisService.getSupplementList(fileId, multimedia.getTotalPackage());
        Boolean isSupplement = ctx.channel().attr(PackageConstant.IS_SUPPLEMENT_ATTR_KEY).get();
        if (CollectionUtils.isEmpty(supplementList)) {
            // 完成 触发上传minio
            if (Multimedia.MultimediaType.matchByValue(multimedia.getMultimediaType(), Multimedia.MultimediaType.VOICE)) {
                mqProducer.sendVoiceChunkUploadFinishedMsg(transferToVoiceChunkUploadFinished(multimedia, fileId));
            }
            ctx.channel().attr(PackageConstant.MULTIMEDIA_ATTR_KEY).set(null);
            ctx.channel().attr(PackageConstant.IS_SUPPLEMENT_ATTR_KEY).set(false);
            String controlName = String.join(PackageConstant.CONTROL_DELIMITER, PackageConstant.MULTIMEDIA_UPLOAD_RESPONSE, Objects.toString(multimedia.getMultimediaId()));
            multimediaUploadResponse(multimedia, controlName);
        } else if (Objects.nonNull(isSupplement) && isSupplement) {
            // 未完成 且 进入补传阶段 触发补传
            String controlName = String.join(PackageConstant.CONTROL_DELIMITER, PackageConstant.MULTIMEDIA_UPLOAD_RESPONSE, Objects.toString(multimedia.getMultimediaId()), Objects.toString(supplementList.get(0)));
            multimediaUploadResponse(multimedia, controlName);
        }
    }

    private void multimediaUploadResponse(Multimedia multimedia, String controlName) {
        String imei = multimedia.getImei();
        String queueKey = terminalService.getCmdQueueByImei(imei);
        TerControl terControl = new TerControl();
        terControl.setImei(imei);
        terControl.setControlName(controlName);
        terControl.setWebCmd(false);
        mqProducer.sendCmdToGatewayProtocol(terControl, queueKey);
    }

    private Voice transferToVoiceChunk(Multimedia multimedia, String fileId) {
        Voice voice = new Voice();
        // 文件名
        voice.setVoiceId(fileId);
        voice.setImei(multimedia.getImei());
        voice.setVoiceContent(multimedia.getMultimediaContent());
        // chunk从0开始，但此协议录音id从1开始，需适配
        voice.setVoiceSeqId(multimedia.getSerialNum() - 1);
        voice.setPackageCount(multimedia.getTotalPackage());
        return voice;
    }

    private Voice transferToVoiceChunkUploadFinished(Multimedia multimedia, String fileId) {
        Voice voice = new Voice();
        // 文件名
        voice.setVoiceId(fileId);
        voice.setImei(multimedia.getImei());
        voice.setState(0);
        voice.setRecTime(DateTimeUtil.getUTCNowTime());
        voice.setPackageCount(multimedia.getTotalPackage());
        return voice;
    }

    private String getFileName(Multimedia multimedia) {
        return multimedia.getImei() + "_" + multimedia.getMultimediaId() + FILE_EXT_DELIMITER + Multimedia.MultimediaFormatEncoding.getExtByCode(multimedia.getMultimediaFormatEncoding());
    }
}
