package com.swd.ljdw.protocol.protoTeltonika.server;

import com.swd.ljdw.protocol.common.ServerHandlerBase;
import com.swd.ljdw.protocol.pojo.Session;

import com.swd.ljdw.protocol.protoTeltonika.constant.TeltonikaConstant;
import com.swd.ljdw.protocol.protoTeltonika.entity.PackageData;
import com.swd.ljdw.protocol.protoTeltonika.service.MsgProcessService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;




@Slf4j
@Component("loginServerHandlerTeltonika")
@ChannelHandler.Sharable
public class LoginServerHandler extends ServerHandlerBase {

    @Autowired
    private SessionManageService sessionManageService;

    @Autowired
    private MsgProcessService msgProcessService;


    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        try {
            ByteBuf buf = (ByteBuf) msg;
            if (buf.getUnsignedShort(0) > 0){
                log.info("Teltonika登录报文："+HexStringUtils.splitHexString(buf));
                parseIdentification(ctx.channel(), buf);
                Session session = sessionManageService.getSessionByChannelId(ctx.channel().id().asLongText());
                PackageData packageData = new PackageData();
                packageData.setSession(session);
                msgProcessService.processPackageData(packageData);
                return;
            }else {
                super.channelRead(ctx,msg);
            }
        }finally {
            ReferenceCountUtil.release(msg);
        }
    }


    private void parseIdentification(Channel channel, ByteBuf buf) {

        int length = buf.readUnsignedShort();
        String imei = buf.toString(buf.readerIndex(), length, StandardCharsets.US_ASCII);
        channel.attr(TeltonikaConstant.TELTONIKA_IMEI_ATTR_KEY).set(imei);
        sessionManageService.addIMEI(channel.id().asLongText(),imei);
        Session sessionByIMEI = sessionManageService.getSessionByIMEI(imei);
        if (sessionByIMEI == null){
            log.warn("平台未添加imei=[{}]",imei);
            return;
        }
        if (channel != null) {
            ByteBuf response = Unpooled.buffer(1);
            response.writeByte(TeltonikaConstant.LOGIN_REPLY);
            log.info("Teltonika 登录回复设备：{}",HexStringUtils.splitHexString(response));
            channel.writeAndFlush(response);
            buf.skipBytes(length);
        }
    }

}
