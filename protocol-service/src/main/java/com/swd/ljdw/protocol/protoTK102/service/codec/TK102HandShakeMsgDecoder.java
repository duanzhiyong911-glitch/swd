package com.swd.ljdw.protocol.protoTK102.service.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.TerminalStatus;
import com.swd.ljdw.protocol.protoTK102.common.PackageConstant;

import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2021/11/19
 */
@Slf4j
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class TK102HandShakeMsgDecoder extends MessageToMessageDecoder<String> {

    private static final int IMEI_START_INDEX = 17;
    private static final int IMEI_LENGTH = 15;
    private static final int IMEI_END_INDEX = IMEI_START_INDEX + IMEI_LENGTH;

    private static final int HSO_START_INDEX = IMEI_END_INDEX;
    private static final int HSO_LENGTH = PackageConstant.HAND_SHAKE_OBJECT.length();
    private static final int HSO_END_INDEX = HSO_START_INDEX + HSO_LENGTH;

    private static final int POWER_FLAG_START_INDEX = HSO_END_INDEX;
    private static final int POWER_FLAG_LENGTH = 1;
    private static final int POWER_FLAG_END_INDEX = POWER_FLAG_START_INDEX + POWER_FLAG_LENGTH;

    private static final int POWER_PERCENT_START_INDEX = POWER_FLAG_END_INDEX;
    private static final int POWER_PERCENT_LENGTH = 2;
    private static final int POWER_PERCENT_END_INDEX = POWER_PERCENT_START_INDEX + POWER_PERCENT_LENGTH;

    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {
        log.info(">>>>>>>>>[终端握手],orgin={}", msg);
        String imei = PackageConstant.IMEI_PREFIX + StringUtil.getSubStringOrThrow(msg,PackageConstant.TRACKER_ID_START_INDEX, PackageConstant.TRACKER_ID_END_INDEX,PackageConstant.DECODE_EXCEPTION);
        if (!StringUtils.isEmpty(imei)) {
            TerminalStatus terminalStatus = new TerminalStatus();
            terminalStatus.setImei(imei);

            // 电量百分比解析
            if (msg.length() >= POWER_PERCENT_END_INDEX) {
                Map<String, String> exDataMap = new HashMap<>(1);
                String powerPercentStr = StringUtil.getSubStringOrThrow(msg,POWER_PERCENT_START_INDEX, POWER_PERCENT_END_INDEX,PackageConstant.DECODE_EXCEPTION);
                exDataMap.put(LocationEumDef.Ext_Power_Percent, String.valueOf(Integer.parseInt(powerPercentStr, PackageConstant.HEX_RADIX)));
                terminalStatus.setExDataMap(exDataMap);
            }

            out.add(terminalStatus);
        }
    }
}
