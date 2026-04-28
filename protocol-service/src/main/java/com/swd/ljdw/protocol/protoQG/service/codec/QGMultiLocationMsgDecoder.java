package com.swd.ljdw.protocol.protoQG.service.codec;

import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoQG.common.PackageConstant;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author LSY
 * @since 2021/12/13
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class QGMultiLocationMsgDecoder extends ByteToMessageDecoder {
    /** 定位包数量 */
    private static final int LOCATION_COUNT_START_INDEX = PackageConstant.BODY_START_INDEX;
    private static final int LOCATION_COUNT_LENGTH = 1;
    private static final int LOCATION_COUNT_END_INDEX = LOCATION_COUNT_START_INDEX + LOCATION_COUNT_LENGTH;

    /** 动态数据 */
    private static final int DYNAMIC_DATA_START_INDEX = LOCATION_COUNT_END_INDEX;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        log.info(">>>>>>>>>[多个定位],orgin={}", HexStringUtils.splitHexString(in));
        byte count = in.getByte(LOCATION_COUNT_START_INDEX);
        int dynamicDataStartIndex = DYNAMIC_DATA_START_INDEX;
        List<Position> positionList = new ArrayList<>(count);
        for (int index = 0; index < count; index++) {
            Position position = new Position();
            int positionLength = SingleLocationDataParser.parsePosition(ctx, in.slice(dynamicDataStartIndex, in.readableBytes() - dynamicDataStartIndex), position);
            dynamicDataStartIndex += positionLength;
            positionList.add(position);
        }
        out.add(positionList);
        in.skipBytes(in.readableBytes());
    }
}
