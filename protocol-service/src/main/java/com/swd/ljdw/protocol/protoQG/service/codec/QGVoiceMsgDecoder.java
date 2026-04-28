package com.swd.ljdw.protocol.protoQG.service.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.pojo.Voice;
import com.swd.ljdw.protocol.protoQG.common.PackageConstant;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author LSY
 * @since 2021/12/21
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class QGVoiceMsgDecoder extends ByteToMessageDecoder {

    private static final int CHUNK_COUNT_START_INDEX = PackageConstant.BODY_START_INDEX;
    private static final int CHUNK_COUNT_LENGTH = 1;
    private static final int CHUNK_COUNT_END_INDEX = CHUNK_COUNT_START_INDEX + CHUNK_COUNT_LENGTH;

    private static final int CHUNK_SEQ_ID_START_INDEX = CHUNK_COUNT_END_INDEX;
    private static final int CHUNK_SEQ_ID_LENGTH = 1;
    private static final int CHUNK_SEQ_ID_END_INDEX = CHUNK_SEQ_ID_START_INDEX + CHUNK_SEQ_ID_LENGTH;

    private static final int CHUNK_CONTENT_START_INDEX = CHUNK_SEQ_ID_END_INDEX;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[录音上传],imei={}", imei);
        log.debug("origin={}", HexStringUtils.splitHexString(in));
        out.add(parse(ctx,in));
        in.skipBytes(in.readableBytes());
    }

    private Voice parse(ChannelHandlerContext ctx, ByteBuf in) {
        Voice voice = new Voice();
        voice.setImei(ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get());
        voice.setPackageCount((int) in.getByte(CHUNK_COUNT_START_INDEX));
        voice.setVoiceSeqId((int) in.getByte(CHUNK_SEQ_ID_START_INDEX));
        int length = in.getShort(PackageConstant.LENGTH_FIELD_START_INDEX);
        length = length - CHUNK_COUNT_LENGTH - CHUNK_SEQ_ID_LENGTH;
        byte[] content = ByteBufUtil.getBytes(in, CHUNK_CONTENT_START_INDEX, length);
        voice.setVoiceContent(content);
        return voice;
    }
}
