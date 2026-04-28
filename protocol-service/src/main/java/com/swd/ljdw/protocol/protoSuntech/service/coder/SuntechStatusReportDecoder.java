package com.swd.ljdw.protocol.protoSuntech.service.coder;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.Position;
import io.netty.channel.ChannelHandler;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author LSY
 * @since 2022/5/5
 */
@Component
@ChannelHandler.Sharable
public class SuntechStatusReportDecoder extends AbstractSuntechGpsDecoder {
    private static final int MODE_INDEX = AbstractSuntechGpsDecoder.IO_INDEX + 1;
    private static final int MSG_NUM_INDEX = MODE_INDEX + 1;
    private static final int H_METER_INDEX = MSG_NUM_INDEX + 1;
    private static final int BCK_VOLT_INDEX = H_METER_INDEX + 1;
    private static final int MSG_TYPE_INDEX = BCK_VOLT_INDEX + 1;

    @Override
    protected void parse(String[] split, Position position) {
        parseBackUpVoltage(split, position);
    }

    /**
     * 解析内置电源电压
     * @param split 信息
     * @param position 定位消息
     */
    private void parseBackUpVoltage(String[] split, Position position) {
        position.getExDataMap().put(LocationEumDef.Ext_Back_Up_Voltage,Objects.toString((int) (Double.parseDouble(split[BCK_VOLT_INDEX]) * 1000L)));
    }
}
