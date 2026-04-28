package com.swd.ljdw.protocol.protoTeltonika.server;

import com.swd.ljdw.protocol.common.event.CmdReplyEvent;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.protoTeltonika.constant.TeltonikaConstant;
import com.swd.ljdw.protocol.protoTeltonika.entity.ReplyMessage;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@ChannelHandler.Sharable
public class ReplyServerHandler extends SimpleChannelInboundHandler<ReplyMessage> {


    @Override
    protected void channelRead0(ChannelHandlerContext ctx, ReplyMessage msg) throws Exception {
        String imei = ctx.channel().attr(TeltonikaConstant.TELTONIKA_IMEI_ATTR_KEY).get();
        log.info(">>>指令回复data:{}",HexStringUtils.splitHexString(msg.getMsgBodyBytes()));
        log.info(">>>指令回复初始报文源：{}", HexStringUtils.splitHexString(msg.getOriginalBytes()));

        byte[] length = BitOperator.getByteRange(msg.getMsgBodyBytes(), 3, 4);
        byte[] data = BitOperator.getByteRange(msg.getMsgBodyBytes(), 7, BitOperator.byteToInteger(length));

        CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
        cmdReplyMsg.setImei(imei);
        cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
        cmdReplyMsg.setControlRspData(new String(data, StandardCharsets.US_ASCII));
        ctx.fireUserEventTriggered(new CmdReplyEvent(cmdReplyMsg));
    }

}
