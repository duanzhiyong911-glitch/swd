package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/4/18
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class GetLocationReplyMsgDecoder extends ByteToMessageDecoder {
    @Autowired
    private TerminalService terminalService;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[位置信息查询应答],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        out.add(parse(ctx, in));
        in.skipBytes(in.readableBytes());
    }

    private CmdReplyMsg parse(ChannelHandlerContext ctx, ByteBuf in) {
        ByteBuf msgBody = PacketUtil.getMsgBody(in);
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        String downFlowId = Objects.toString(msgBody.readUnsignedShort());
        msgBody = msgBody.discardReadBytes();
        Terminal typeByImei = terminalService.getTypeByImei(imei);
        Position position = PositionParser.parseMsgBody(ctx, msgBody, typeByImei);
        PositionParser.postHandle(position, typeByImei);
        CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
        cmdReplyMsg.setImei(imei);
        cmdReplyMsg.setDownFlowId(downFlowId);
        cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
        cmdReplyMsg.setControlRspData(JSON.toJSONString(position));
        return cmdReplyMsg;
    }
}
