package com.swd.ljdw.protocol.protoSuntech.service.coder;

import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoSuntech.common.enums.AlarmCode;
import io.netty.channel.ChannelHandler;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/5/6
 */
@Component
@ChannelHandler.Sharable
public class SuntechAlertReportDecoder extends AbstractSuntechGpsDecoder{
    private static final int ALERT_ID_INDEX = AbstractSuntechGpsDecoder.IO_INDEX + 1;
    private static final int H_METER_INDEX = ALERT_ID_INDEX + 1;
    private static final int BCK_VOLT_INDEX = H_METER_INDEX + 1;
    private static final int MSG_TYPE_INDEX = BCK_VOLT_INDEX + 1;

    @Override
    protected void parse(String[] split, Position position) {
        String alertType = split[ALERT_ID_INDEX];
        position.getAlarmSet().add(AlarmCode.getAlarmType(alertType));
    }
}
