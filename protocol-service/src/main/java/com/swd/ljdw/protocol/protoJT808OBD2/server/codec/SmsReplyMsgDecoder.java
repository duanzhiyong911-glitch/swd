package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;


import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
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

/**
 * 短信应答透传协议解码器
 * 消息ID：0x1300
 * 
 * @author LSY
 * @since 2024/12/19
 */
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Slf4j
public class SmsReplyMsgDecoder extends ByteToMessageDecoder {

    private static final int REPLY_FLOW_ID_INDEX = 0;
    private static final int REPLY_FLOW_ID_LENGTH = 2;
    private static final int TEXT_INFO_INDEX = REPLY_FLOW_ID_INDEX + REPLY_FLOW_ID_LENGTH;
    private static final int MAX_TEXT_INFO_LENGTH = 256;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[短信应答透传协议],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        out.add(parse(ctx, in));
        in.skipBytes(in.readableBytes());
    }

    private CmdReplyMsg parse(ChannelHandlerContext ctx, ByteBuf in) {
        CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        ByteBuf msgBody = PacketUtil.getMsgBody(in);
        
        // 读取应答流水号（WORD，2字节）
        int replyFlowId = msgBody.getUnsignedShort(REPLY_FLOW_ID_INDEX);
        
        // 读取文本信息（STRING，最长为256字节，经unicode编码）
        int textInfoLength = msgBody.readableBytes() - REPLY_FLOW_ID_LENGTH;
        if (textInfoLength > MAX_TEXT_INFO_LENGTH) {
            textInfoLength = MAX_TEXT_INFO_LENGTH;
        }
        if (textInfoLength > 0) {
            byte[] textInfoBytes = ByteBufUtil.getBytes(msgBody, TEXT_INFO_INDEX, textInfoLength);
            String textInfo = new String(textInfoBytes, StandardCharsets.UTF_16BE);
            cmdReplyMsg.setControlRspData(textInfo);
        }
        
        cmdReplyMsg.setImei(imei);
        cmdReplyMsg.setDownFlowId(String.valueOf(replyFlowId));
        cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
        
        return cmdReplyMsg;
    }
}
