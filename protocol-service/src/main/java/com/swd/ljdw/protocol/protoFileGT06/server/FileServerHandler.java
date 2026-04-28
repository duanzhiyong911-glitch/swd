/**
 *
 */
package com.swd.ljdw.protocol.protoFileGT06.server;

import com.swd.ljdw.protocol.common.ServerHandlerBase;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoFileGT06.entity.PackageData;
import com.swd.ljdw.protocol.protoFileGT06.service.MsgDecoder;
import com.swd.ljdw.protocol.protoFileGT06.service.MsgProcessService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.AttributeUtil;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component("fileServerHandlerGT06")
@Sharable
public class FileServerHandler extends ServerHandlerBase {

    @Autowired
    private MsgDecoder decoder;
    @Autowired
    private MsgProcessService msgProcessService;
    @Autowired
    private SessionManageService sessionManageService;

    //客户端发消息会触发此函数
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        byte[] bs = (byte[]) msg;
        //防止socket字节流攻击
        if (bs.length > 21504) {
            log.warn("socket字节流攻击，报文长度{}", bs.length);
            return;
        }
        //字节数据转换为消息结构的实体类，校验，解析消息头
        Integer startCode = BitOperator.parseIntFromBytes(bs, 0, 1);
        byte[] data = BitOperator.getByteRange(bs, 2, bs.length - 4);

        log.debug("转义的十六进制报文长度{},开始位{}", data.length, startCode);
        try {
            PackageData pkg = decoder.parsePackageData(data, startCode);
            if (pkg == null) {
                log.warn("消息头解析异常，原始报文={}", HexStringUtils.toHexString(bs));
                return;
            }

            pkg.setOriginalBytes(bs);

            //根据消息ID解析消息体的内容
            String channelId = ctx.channel().id().asLongText();
            Session session = sessionManageService.getSessionByChannelId(channelId);
            if (session == null) {
                session = sessionManageService.addChannel(ctx);
            }
            pkg.setSession(session);

            msgProcessService.processPackageData(pkg);
        } catch (Exception e) {
            log.error("{}数据解析异常,原始报文={},异常信息", AttributeUtil.getProtocolName(ctx), HexStringUtils.splitHexString(bs), e);
        } finally {
            PlatformFlagContext.reset();
        }
    }

}
