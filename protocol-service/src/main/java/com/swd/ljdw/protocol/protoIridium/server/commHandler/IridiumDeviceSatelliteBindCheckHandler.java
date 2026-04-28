package com.swd.ljdw.protocol.protoIridium.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.SessionHandler;
import com.swd.ljdw.protocol.constant.PlatformFlag;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoIridium.common.PackageConstant;
import com.swd.ljdw.protocol.protoIridium.common.PacketUtil;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.NoSuchElementException;
import java.util.Objects;


/**
 * @author ch
 */
@Slf4j
@Component
@ChannelHandler.Sharable
@RequiredArgsConstructor
public class IridiumDeviceSatelliteBindCheckHandler extends ChannelInboundHandlerAdapter {
    private final RedisService redisService;
    private final SessionManageService sessionManageService;
    private final TerminalService terminalService;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object obj) throws Exception {
        ByteBuf msg = (ByteBuf) obj;
        String satelliteId = PacketUtil.getSatelliteId(msg);
        // 通过卫星模组id，获取对应的设备imei
        String imei = redisService.hgetByPlatform(PlatformFlag.SAAS, RedisConstant.SATELLITE_MODULE_DEVICE_HASH_KEY, satelliteId);

        PlatformFlagContext.set(terminalService.getPlatformFlag(imei));

        Channel channel = ctx.channel();
        if (StringUtil.isNotBlank(imei)) {
            channel.attr(PackageConstant.IMEI_ATTR_KEY).set(imei);
            Session session = ctx.channel().attr(SessionHandler.SESSION_ATTR_KEY).get();
            if (Objects.isNull(session)) {
                throw new NoSuchElementException("can not found attributeKey of " + SessionHandler.SESSION_KEY);
            }
            // imei 实际存储 的是卫星模组id
            session.setImei(satelliteId);
            sessionManageService.addIMEI(session.getChannelId(), satelliteId);
            log.info("卫星模组id:{},绑定的设备imei:{}", satelliteId, imei);
        } else {
            log.warn("卫星模组id:{} 未认证卫星模组消息，不做处理", satelliteId);
            msg.skipBytes(msg.readableBytes());
            return;
        }
        super.channelRead(ctx, obj);
    }

}
