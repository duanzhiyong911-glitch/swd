package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.UpdateStatusHandler;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.util.BCD8421Operater;
import com.swd.ljdw.protocol.util.HexStringUtils;

import com.swd.ljdw.protocol.util.NumberUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author LSY
 * @since 2022/9/13
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class VideoListMsgDecoder extends ByteToMessageDecoder {
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String channelImei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        if(ctx.pipeline().get(UpdateStatusHandler.class) != null && StringUtils.isEmpty(channelImei)){
            ctx.pipeline().remove(UpdateStatusHandler.class);
        }
        byte[] imeiByteArr = ByteBufUtil.getBytes(in, PackageConstant.PHONE_NUM_INDEX, PackageConstant.PHONE_NUM_LENGTH);
        String phoneNum = NumberUtils.addZeroForNum(Long.valueOf(BCD8421Operater.bcdString(imeiByteArr)),12);
        String imei = PacketUtil.phoneToImei(phoneNum);
        Channel channel = ctx.channel();
        channel.attr(SessionCheckHandler.IMEI_ATTR_KEY).set(imei);
        log.info(">>>>>>>>>[终端上传音视频资源列表],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        try {
            out.add(VideoListParser.parse(ctx, in));
        } catch (Exception e) {
            log.warn("imei:{},音视频列表解析异常：{}", phoneNum, e.getMessage());
        }
        in.skipBytes(in.readableBytes());
    }

}
