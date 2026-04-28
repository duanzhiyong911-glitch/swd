package com.swd.ljdw.protocol.protoSuntech.service.coder;

import com.swd.ljdw.protocol.pojo.TerminalStatus;
import com.swd.ljdw.protocol.protoSuntech.common.PackageConstant;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author LSY
 * @since 2022/5/5
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class SuntechKeepAliveReportDecoder extends MessageToMessageDecoder<String> {
    private static final int HDR_INDEX = 0;
    private static final int DEV_ID_INDEX = HDR_INDEX + 1;

    @Override
    protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) throws Exception {
        String[] split = PackageConstant.splitStrMsg(msg);
        String imei = PackageConstant.deviceIdToImei(split[DEV_ID_INDEX]);
        log.info(">>>>>>>>>[心跳信息],imei={},origin={}", imei, msg);
        TerminalStatus terminalStatus = new TerminalStatus();
        terminalStatus.setImei(imei);
        out.add(terminalStatus);
    }
}
