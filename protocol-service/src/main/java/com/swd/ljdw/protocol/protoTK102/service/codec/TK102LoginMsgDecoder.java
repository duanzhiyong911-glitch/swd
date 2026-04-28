package com.swd.ljdw.protocol.protoTK102.service.codec;

import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoTK102.common.PackageConstant;

import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/16
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class TK102LoginMsgDecoder extends MessageToMessageDecoder<String> {
    private static final int IMEI_START_INDEX = 17;
    private static final int IMEI_LENGTH = 15;
    private static final int IMEI_END_INDEX = IMEI_START_INDEX + IMEI_LENGTH;

    private static final int GPS_DATA_OFFSET = IMEI_END_INDEX;

    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {
        log.info(">>>>>>>>>[终端登录],orgin={}", msg);
        String imei = PackageConstant.IMEI_PREFIX + StringUtil.getSubStringOrThrow(msg,PackageConstant.TRACKER_ID_START_INDEX, PackageConstant.TRACKER_ID_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        if (!StringUtils.isEmpty(imei)) {
            Position position = GpsDataParser.parse(imei, StringUtil.getSubStringOrThrow(msg,GPS_DATA_OFFSET,PackageConstant.DECODE_EXCEPTION));
            if (Objects.isNull(position)) {
                return;
            }
            out.add(position);
        }
    }
}
