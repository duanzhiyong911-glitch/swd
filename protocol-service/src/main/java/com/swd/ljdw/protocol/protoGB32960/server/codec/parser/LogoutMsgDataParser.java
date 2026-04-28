package com.swd.ljdw.protocol.protoGB32960.server.codec.parser;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.protoGB32960.entity.VehicleLogoutMsg;
import com.swd.ljdw.protocol.util.BitOperator;

public class LogoutMsgDataParser extends MsgDecoderBase {
    public static VehicleLogoutMsg parse(byte[] data) {


        String logoutTime = parseTimeFromBytes(data, 0);
        int logoutSequence = BitOperator.byteToInteger(BitOperator.getByteRange(data, 6, 2));
        return VehicleLogoutMsg.builder()
                .logoutTime(logoutTime)
                .logoutSequence(logoutSequence)
                .build();

    }
}
