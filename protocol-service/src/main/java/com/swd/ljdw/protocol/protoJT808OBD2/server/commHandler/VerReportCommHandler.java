package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.constant.CarInfoConstant;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.CarInfoMsg;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.VerReportMsg;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.util.BCD8421Operater;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collections;

/**
 * @author LSY
 * @since 2022/9/14
 */
@Component
@ChannelHandler.Sharable
public class VerReportCommHandler extends AbstractCommHandler<VerReportMsg> {
    @Autowired
    private MQProducer mqProducer;

    private static final int BODY_LENGTH = 11;
    private static final int CAR_TYPE_ID = 0;
    private static final int DISPLACEMENT = 0;
    private static final int UPGRADE_FLAG = 0;

    @Override
    protected Object process(ChannelHandlerContext ctx, VerReportMsg msg) throws Exception {
        CarInfoMsg carInfoMsg = new CarInfoMsg(msg.getImei(), Collections.singletonMap(CarInfoConstant.VIN, msg.getVin()), LocalDateTime.now(ZoneOffset.UTC));
        mqProducer.sendCarInfoMsg(carInfoMsg);

        Channel channel = ctx.channel();
        channel.attr(PackageConstant.MSG_PROPERTIES_ATTR_KEY).set(Unpooled.copyShort(BODY_LENGTH));
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.VER_REPORT_REPLY_COMM));
        String dateTime = LocalDateTime.now().format(PacketShare.DATE_TIME_FORMATTER);
        return Unpooled.buffer(BODY_LENGTH)
                .writeBytes(Unpooled.copiedBuffer(BCD8421Operater.stringBcd(dateTime)))
                .writeShort(CAR_TYPE_ID)
                .writeShort(DISPLACEMENT)
                .writeByte(UPGRADE_FLAG);
    }
}
