package com.swd.ljdw.protocol.protoTK102.service.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoTK102.common.PackageConstant;

import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/18
 */
@Slf4j
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class GpsMsgDecoder extends MessageToMessageDecoder<String> {

    private static final int GPS_DATA_OFFSET = 17;

    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {

        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        if (Objects.isNull(imei)) {
            throw new NoSuchElementException("can not found attributeKey of " + SessionCheckHandler.IMEI_ATTR_KEY);
        }
        log.info(">>>>>>>[位置信息],imei={},orgin={}",imei, msg);

        Position position = GpsDataParser.parse(imei, StringUtil.getSubStringOrThrow(msg,GPS_DATA_OFFSET, PackageConstant.DECODE_EXCEPTION));
        if (Objects.isNull(position)) {
            return;
        }

        out.add(position);
    }
}
