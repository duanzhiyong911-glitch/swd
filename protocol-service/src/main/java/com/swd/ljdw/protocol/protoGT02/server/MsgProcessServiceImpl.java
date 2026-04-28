package com.swd.ljdw.protocol.protoGT02.server;

import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.util.HexStringUtils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2021/12/15
 */
@Slf4j
@Service("msgProcessServiceGT02")
public class MsgProcessServiceImpl extends MsgProcessServiceBase {
    @Override
    protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {
        String controlName = terControl.getControlName();
        String downFlowIdStr = LocalDateTime.now().format(PacketShare.TIME_FORMATTER);
        String[] split = controlName.split(PacketShare.COMMA,2);
        String comm = String.join(PacketShare.COMMA, split[0], downFlowIdStr);
        if (split.length > 1) {
            comm = String.join(PacketShare.COMMA,
                    comm, split[1]);
        }

        byte[] msg = comm.getBytes(StandardCharsets.US_ASCII);
        sendCmdDown(terControl, mqMsg, Long.parseLong(downFlowIdStr), msg);
        log.info("<<<<<[下发指令],data={},com={}", HexStringUtils.toHexString(msg), comm);
    }
}
