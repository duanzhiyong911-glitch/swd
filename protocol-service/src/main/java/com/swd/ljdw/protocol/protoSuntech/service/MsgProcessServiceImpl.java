package com.swd.ljdw.protocol.protoSuntech.service;

import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoSuntech.common.PackageConstant;
import com.swd.ljdw.protocol.util.HexStringUtils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/**
 * @author LSY
 * @since 2022/4/28
 */
@Slf4j
@Service("msgProcessServiceSuntech")
public class MsgProcessServiceImpl extends MsgProcessServiceBase {

    @Override
    protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {
        String controlName = terControl.getControlName();
        byte[] msg = controlName.getBytes(StandardCharsets.US_ASCII);
        sendCmdDown(terControl, mqMsg, PackageConstant.DOWN_FLOW_ID, msg);
        log.info("<<<<<[下发指令],data={},com={}", HexStringUtils.toHexString(msg), controlName);
    }
}
