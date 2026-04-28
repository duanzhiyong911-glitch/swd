package com.swd.ljdw.protocol.protoConcox.service.codec;

import com.swd.ljdw.protocol.common.channelHandler.CRC16CheckerHandler;
import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.protoConcox.common.PackageConstant;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author LSY
 * @since 2022/1/13
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class ConcoxReplyMsgDecoder extends ByteToMessageDecoder {
    private static final int DOWN_FLOW_ID_LENGTH = 4;
    private static final int ENCODING_LENGTH = 1;

    private static final Map<Byte, Charset> ENCODING_MAP = new HashMap<>(2);
    static {
        ENCODING_MAP.put((byte) 0x01, StandardCharsets.US_ASCII);
        ENCODING_MAP.put((byte) 0x02, StandardCharsets.UTF_16BE);
    }

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[终端回复],imei{},orgin={}", imei, HexStringUtils.splitHexString(in));
        Integer bodyStartIndex = ctx.channel().attr(PackageConstant.BODY_START_INDEX_ATTR_KEY).get();
        CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
        cmdReplyMsg.setImei(imei);
        cmdReplyMsg.setDownFlowId(Objects.toString(in.getInt(bodyStartIndex)));
        bodyStartIndex += DOWN_FLOW_ID_LENGTH;
        cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
        parseContent(in, bodyStartIndex, cmdReplyMsg);
        out.add(cmdReplyMsg);
        in.skipBytes(in.readableBytes());
    }

    private void parseContent(ByteBuf in, Integer bodyStartIndex, CmdReplyMsg cmdReplyMsg) {
        byte encoding = in.getByte(ENCODING_LENGTH);
        bodyStartIndex += ENCODING_LENGTH;
        int contentLength = in.readableBytes() - bodyStartIndex - PackageConstant.SN_LENGTH - CRC16CheckerHandler.CRC_LENGTH - PackageConstant.END_SYMBOL.length;
        byte[] contentByteArr = ByteBufUtil.getBytes(in, bodyStartIndex, contentLength);
        cmdReplyMsg.setControlRspData(new String(contentByteArr,ENCODING_MAP.get(encoding)));
    }
}
