package com.swd.ljdw.protocol.protoTK102.service.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoTK102.common.PackageConstant;
import com.swd.ljdw.protocol.protoTK102.common.enums.AlarmExtCode;

import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * @author LSY
 * @since 2021/11/24
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class AlarmExtMsgDecoder extends MessageToMessageDecoder<String> {
    private static final int ALARM_START_INDEX = 17;
    private static final int ALARM_LENGTH = 1;
    private static final int ALARM_END_INDEX = ALARM_START_INDEX + ALARM_LENGTH;

    private static final int GPS_DATA_OFFSET = ALARM_END_INDEX;

    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {

        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        if (Objects.isNull(imei)) {
            throw new NoSuchElementException("can not found attributeKey of " + SessionCheckHandler.IMEI_ATTR_KEY);
        }
        log.info(">>>>>>>[报警信息],imei={},orgin={}",imei, msg);

        Position position = GpsDataParser.parse(imei, StringUtil.getSubStringOrThrow(msg,GPS_DATA_OFFSET,PackageConstant.DECODE_EXCEPTION));
        if (Objects.isNull(position)) {
            return;
        }

        String alarmCode = StringUtil.getSubStringOrThrow(msg,ALARM_START_INDEX, ALARM_END_INDEX, PackageConstant.DECODE_EXCEPTION);
        int alarmType = AlarmExtCode.getAlarmType(alarmCode);
        Set<Integer> alarmSet = position.getAlarmSet();
        if (CollectionUtils.isEmpty(alarmSet)) {
            alarmSet = new HashSet<>(1);
            position.setAlarmSet(alarmSet);
        }
        alarmSet.add(alarmType);

        out.add(position);
    }
}
