package com.swd.ljdw.protocol.protoSuntech.service.coder;

import com.swd.ljdw.protocol.pojo.TerminalStatus;
import com.swd.ljdw.protocol.protoSuntech.common.PackageConstant;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author LSY
 * @since 2022/5/6
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class SuntechKeepAliveReportZipDecoder extends ByteToMessageDecoder {
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = PackageConstant.getImeiZip(in);
        log.info(">>>>>>>>>[心跳信息],imei={},origin={}", imei, ByteBufUtil.hexDump(in));
        TerminalStatus terminalStatus = new TerminalStatus();
        terminalStatus.setImei(imei);
        in.skipBytes(in.readableBytes());
        out.add(terminalStatus);
    }
}
