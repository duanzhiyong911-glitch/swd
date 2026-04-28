package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.util.BitOperator;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;

/**
 * @author LJY
 * @since 2022/12/26
 */
public class SoftwareInfoParser {

    private static final int DOWN_FLOW_ID_INDEX = 0;
    public static CmdReplyMsg parse(ChannelHandlerContext ctx, ByteBuf in) {
        ByteBuf msgBody = PacketUtil.getMsgBody(in);
        CmdReplyMsg cmdReplyMsg = parseMsgBody(ctx, msgBody, in);
        return cmdReplyMsg;
    }

    public static CmdReplyMsg parseMsgBody(ChannelHandlerContext ctx, ByteBuf msgBody, ByteBuf in) {
        int msgProperties = in.getUnsignedShort(PackageConstant.MSG_PROPERTIES_INDEX);
        int msgBodyLength = BitOperator.getBitRange(msgProperties, 0, PackageConstant.MSG_LENGTH_LENGTH - 1);
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        CmdReplyMsg cmdReplyMsg = new CmdReplyMsg();
        //去除第一个字节
        byte[] bytes = ByteBufUtil.getBytes(msgBody,1,msgBodyLength-1);

        String downFlowId = ctx.channel().attr(DeviceReplyMsgDecoder.DOWN_FLOW_ID_ATTR_KEY).get();
        cmdReplyMsg.setControlRspData(new String(bytes, PacketShare.STRING_UTF8));
        cmdReplyMsg.setImei(imei);
        cmdReplyMsg.setControlRet(TerControlConstant.CONTROL_RET_RSP_SUCC);
        cmdReplyMsg.setDownFlowId(downFlowId);
        return cmdReplyMsg;
    }
}
