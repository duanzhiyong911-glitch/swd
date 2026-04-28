package com.swd.ljdw.protocol.protoCoBan.server;

import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.ControlType;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoCoBan.common.PackageConstant;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.util.AttributeKey;
import io.netty.util.CharsetUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.StringJoiner;

/**
 * @author ch
 * @since 2024/8/12
 */
@Slf4j
@Service("msgProcessServiceCoBan")
public class MsgProcessServiceImpl extends MsgProcessServiceBase {
    public static final AttributeKey<String> DOWN_FLOW_ID_ATTR_KEY = AttributeKey.valueOf("DOWN_FLOW_ID");
    @Autowired
    private SessionManageService sessionManageService;
    @Autowired
    private RedisService redisService;

    @Override
    protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {
        String imei = terControl.getImei();
        Session session = sessionManageService.getSessionByIMEI(imei);
        if (session == null) {
            log.info("设备断线指令无法下发,imei=[{}]", imei);
            return;
        }
        String controlName = terControl.getControlName();
        Long downFlowId = redisService.increOne(RedisConstant.SerNo + imei);
        if (downFlowId > Short.MAX_VALUE) {
            downFlowId = 0L;
            redisService.add(RedisConstant.SerNo + imei, Objects.toString(downFlowId));
        }

        byte[] msg = null;
        // 自定义指令
        if (terControl.getControlType().equals(ControlType.REMOTE_TYPE_CUSTOM)) {
            // 下发指令编码
            msg = controlName.getBytes(CharsetUtil.US_ASCII);
        } else {
            // 下发指令编码
            String commandEncodeStr = encode303GCommandStr(imei, controlName);
            msg = commandEncodeStr.getBytes(CharsetUtil.US_ASCII);
        }

        redisService.add(RedisConstant.Order + imei + "." + downFlowId, mqMsg.getSerNo(), RedisConstant.DownFlowIdSec);
        redisService.add(RedisConstant.OrderControl + imei + "." + downFlowId, terControl.getControlName(), RedisConstant.DownFlowIdSec);
        session.getCtx().channel().attr(DOWN_FLOW_ID_ATTR_KEY).set(String.valueOf(downFlowId));
        sendCmdDown(terControl, mqMsg, downFlowId, msg);
        log.info("<<<<<[下发文本指令],imei={},data={},com={}", imei, HexStringUtils.splitHexString(msg), controlName);
    }

    private static String encode303GCommandStr(String imei, String controlName) {
        StringJoiner respPack = new StringJoiner(",");
        respPack.add(PackageConstant.RESP_PREFIX)
                .add("imei:" + imei)
                .add(controlName);
        return respPack.toString();
    }
}
