package com.swd.ljdw.protocol.protoJT808OBD2.common;

import com.swd.ljdw.protocol.constant.ImeiHead;
import com.swd.ljdw.protocol.util.BitOperator;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;

/**
 * @author LSY
 * @since 2022/9/8
 */
@Slf4j
public class PacketUtil {


    private static final int BODY_LENGTH = 5;

    /**
     * 获取消息体开始下标
     *
     * @return 消息体开始下标
     */
    public static ByteBuf getMsgBody(ByteBuf in) {
        int msgProperties = in.getUnsignedShort(PackageConstant.MSG_PROPERTIES_INDEX);
        int subcontractFlag = BitOperator.getBitAt(msgProperties, PackageConstant.SUBCONTRACT_FLAG_INDEX);
        int msgBodyStartIndex = PackageConstant.MSG_FLOW_ID_INDEX + PackageConstant.MSG_FLOW_ID_LENGTH;
        if (subcontractFlag == PackageConstant.SUBCONTRACTED) {
            msgBodyStartIndex += PackageConstant.MSG_CHUNK_COUNT_LENGTH + PackageConstant.MSG_CHUNK_ID_LENGTH;
        }
        int msgBodyLength = BitOperator.getBitRange(msgProperties, 0, PackageConstant.MSG_LENGTH_LENGTH - 1);
        ByteBuf msgBody = Unpooled.buffer(msgBodyLength);
        ByteBuf inTemp = Unpooled.copiedBuffer(in);
        msgBody.writeBytes(inTemp, msgBodyStartIndex, msgBodyLength);
        return msgBody;
    }

    /**
     * 终端手机号转为imei号
     * @param phone 终端手机号
     * @return imei号
     */
    public static String phoneToImei(String phone) {
        return ImeiHead.JT808OBD2 + phone;
    }

    /**
     * 获取平台通用应答
     * @param ctx 上下文
     * @param res 结果
     * @return 平台通用应答ByteBuf
     */
    public static ByteBuf getPlatformReplyCommBody(ChannelHandlerContext ctx, byte res) {
        Channel channel = ctx.channel();
        ByteBuf body = Unpooled.buffer(PackageConstant.PLATFORM_REPLY_COMM_BODY_LENGTH);
        body.writeBytes(Unpooled.copiedBuffer(channel.attr(PackageConstant.MSG_FLOW_ID_ATTR_KEY).get()))
                .writeBytes(Unpooled.copiedBuffer(channel.attr(PackageConstant.MSG_ID_ATTR_KEY).get()))
                .writeByte(res);
        channel.attr(PackageConstant.MSG_PROPERTIES_ATTR_KEY).set(Unpooled.copyShort(body.readableBytes()));
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.PLATFORM_REPLY_COMM));
        return body;
    }
}
