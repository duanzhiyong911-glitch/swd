package com.swd.ljdw.protocol.protoConcox.service.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.TerminalStatus;
import com.swd.ljdw.protocol.protoConcox.common.PackageConstant;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2022/1/12
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class ConcoxHeartBeatMsgDecoder extends ByteToMessageDecoder {
    private static final int TER_INFO_LENGTH = 1;
    private static final int POWER_LEVEL_LENGTH = 1;
    private static final int GSM_SIGNAL_LENGTH = 1;
    private static final int LANG_EXT_PORT_LENGTH = 2;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[心跳信息],imei={},orgin={}", imei, HexStringUtils.splitHexString(in));
        int bodyStartIndex = ctx.channel().attr(PackageConstant.BODY_START_INDEX_ATTR_KEY).get();
        TerminalStatus terminalStatus = new TerminalStatus();
        terminalStatus.setImei(imei);
        Map<String,String> exDataMap = new HashMap<>(1);
        byte powerLevel = in.getByte(bodyStartIndex + TER_INFO_LENGTH + POWER_LEVEL_LENGTH);
        exDataMap.put(LocationEumDef.Ext_Power_Percent, PackageConstant.POWER_LEVEL_MAP[powerLevel]);
        terminalStatus.setExDataMap(exDataMap);
        out.add(terminalStatus);
        in.skipBytes(in.readableBytes());
    }
}
