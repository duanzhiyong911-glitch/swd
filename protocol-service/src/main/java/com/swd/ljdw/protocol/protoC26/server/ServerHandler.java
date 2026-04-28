package com.swd.ljdw.protocol.protoC26.server;

import com.swd.ljdw.protocol.common.ServerHandlerBase;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoC26.entity.PackageData;
import com.swd.ljdw.protocol.protoC26.service.MsgDecoder;
import com.swd.ljdw.protocol.protoC26.service.MsgProcessService;
import com.swd.ljdw.protocol.protoC26.common.PacketConstant;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.AttributeUtil;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import io.netty.channel.ChannelHandler.Sharable;

@Slf4j
@Component("serverHandlerC26")
@Sharable
public class ServerHandler extends ServerHandlerBase {
    @Autowired
    private MsgDecoder decoder;
    @Autowired
    private MsgProcessService msgProcessService;
    @Autowired
    private SessionManageService sessionManageService;

    //客户端发消息会触发此函数
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

        try {
            ByteBuf buf = (ByteBuf) msg;
            log.debug("ip=[{}],hex=[{}]", ctx.channel().remoteAddress(), HexStringUtils.splitHexString(buf));
            //防止socket字节流攻击
            if (buf.readableBytes() > PacketShare.MAX_FRAME_LENGTH) {
                return;
            }
            if (buf.readableBytes() < PacketConstant.LEN_BASEPKG) {
                return;
            }

            byte[] bs = new byte[buf.readableBytes()];
            buf.readBytes(bs);

            boolean startMatch = BitOperator.byteMatch(bs, 0, 1, PacketConstant.START_CODE);
            if (!startMatch) {
                return;
            }

            try {
                //字节数据转换为消息结构的实体类；校验，解析消息头
                PackageData pkg = decoder.parsePackageData(BitOperator.getByteRange(bs, 2, bs.length - 2));
                if (pkg == null) {
                    log.warn("{}消息头解析异常，原始报文={}", AttributeUtil.getProtocolName(ctx), HexStringUtils.toHexString(bs));
                    return;
                }

                pkg.setOriginalBytes(bs);

                //根据消息ID解析消息体的内容
                String channelId = ctx.channel().id().asLongText();
                Session session = sessionManageService.getSessionByChannelId(channelId);
                if (session == null) {
                    session = sessionManageService.addChannel(ctx);
                }
                pkg.setSession(session);

                msgProcessService.processPackageData(pkg);
            } catch (Exception e) {
                log.error("{}数据解析异常,原始报文={},异常信息", AttributeUtil.getProtocolName(ctx), HexStringUtils.splitHexString(bs), e);
            }
        } finally {
            PlatformFlagContext.reset();
            ReferenceCountUtil.release(msg);
        }
    }
}
