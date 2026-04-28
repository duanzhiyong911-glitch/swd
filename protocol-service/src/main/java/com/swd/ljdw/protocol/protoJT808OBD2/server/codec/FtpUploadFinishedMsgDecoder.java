package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;


import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.event.CmdReplyEvent;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.FtpUploadMsg;
import com.swd.ljdw.protocol.util.BitOperator;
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

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Slf4j
public class FtpUploadFinishedMsgDecoder extends ByteToMessageDecoder {
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[视频上传回应],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        ByteBuf msgBody = PacketUtil.getMsgBody(in);
        byte[] answerNoBytes = ByteBufUtil.getBytes(msgBody, 0, 2);
        byte[] resultBytes = ByteBufUtil.getBytes(msgBody, 2, 1);
        FtpUploadMsg ftpUploadMsg = new FtpUploadMsg();
        ftpUploadMsg.setImei(imei);
        ftpUploadMsg.setAnswerNo(HexStringUtils.splitHexString(answerNoBytes));
        ftpUploadMsg.setResult(BitOperator.byteToInteger(resultBytes));
        log.info(">>>>>>>>>[视频上传结果],imei={},结果={}", imei, ftpUploadMsg.getResult() == 0 ? "成功" : "失败");
        // 触发指令回复事件
        CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
        cmdReplyMsg.setImei(imei);
        cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
        cmdReplyMsg.setControlRspData(ftpUploadMsg.getResult() == 0 ? "成功" : "失败");
        ctx.fireUserEventTriggered(new CmdReplyEvent(cmdReplyMsg));
        // 向下游传递消息
        out.add(ftpUploadMsg);
        in.skipBytes(in.readableBytes());
    }
}
