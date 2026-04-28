package com.swd.ljdw.protocol.protoST906.server;

import com.swd.ljdw.protocol.common.ServerHandlerBase;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoST906.entity.PackageData;
import com.swd.ljdw.protocol.protoST906.service.MsgDecoder;
import com.swd.ljdw.protocol.protoST906.service.MsgProcessService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.AttributeUtil;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component("serverHandlerST906")
@ChannelHandler.Sharable
public class ServerHandler extends ServerHandlerBase {
    @Autowired
    private MsgDecoder msgDecoder;
    @Autowired
    private MsgProcessService msgProcessService;
    @Autowired
    private SessionManageService sessionManageService;


    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        try {
            byte[] bs = (byte[]) msg;
            log.debug("ip=[{}],hex=[{}]", ctx.channel().remoteAddress(), HexStringUtils.toHexString(bs));

            Integer startCode = BitOperator.parseIntFromBytes(bs, 0, 1);
            log.debug("转义的十六进制报文{},开始位{}", HexStringUtils.toHexString(bs), startCode);


            PackageData pkg = msgDecoder.parsePackageData(bs);
            if (pkg == null) {
                log.warn("{}消息头解析异常，原始报文={}", AttributeUtil.getProtocolName(ctx), HexStringUtils.toHexString(bs));
                return;
            }
            //根据消息ID解析消息体内容
            String channelId = ctx.channel().id().asLongText();
            Session session = sessionManageService.getSessionByChannelId(channelId);
            if (session == null) {
                session = sessionManageService.addChannel(ctx);
            }
            pkg.setSession(session);
            try {
                msgProcessService.processPackageData(pkg);
            } catch (Exception e) {
                log.error("{}数据解析异常,原始报文={},异常信息", AttributeUtil.getProtocolName(ctx), bs, e);
            }
        } finally {
            PlatformFlagContext.reset();
            ReferenceCountUtil.release(msg);
        }
    }

}
