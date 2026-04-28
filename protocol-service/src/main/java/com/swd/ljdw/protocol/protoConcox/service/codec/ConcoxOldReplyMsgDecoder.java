package com.swd.ljdw.protocol.protoConcox.service.codec;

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

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2022/1/13
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class ConcoxOldReplyMsgDecoder extends ByteToMessageDecoder {
    private static final int REPLY_LENGTH_LENGTH = 1;
    private static final int DOWN_FLOW_ID_LENGTH = 4;
    private static final int LANG_LENGTH = 2;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[终端回复(旧版本)],imei{},orgin={}", imei, HexStringUtils.splitHexString(in));
        Integer bodyStartIndex = ctx.channel().attr(PackageConstant.BODY_START_INDEX_ATTR_KEY).get();
        CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
        cmdReplyMsg.setImei(imei);
        byte replyLength = in.getByte(bodyStartIndex);
        bodyStartIndex += REPLY_LENGTH_LENGTH;
        cmdReplyMsg.setDownFlowId(Objects.toString(in.getInt(bodyStartIndex)));
        bodyStartIndex += DOWN_FLOW_ID_LENGTH;
        byte[] contentByteArr = ByteBufUtil.getBytes(in, bodyStartIndex, replyLength);
        cmdReplyMsg.setControlRspData(new String(contentByteArr, StandardCharsets.UTF_8));
        cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
        out.add(cmdReplyMsg);
        in.skipBytes(in.readableBytes());
    }
}
