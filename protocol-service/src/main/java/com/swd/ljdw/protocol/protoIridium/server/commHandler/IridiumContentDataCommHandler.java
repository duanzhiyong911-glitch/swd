package com.swd.ljdw.protocol.protoIridium.server.commHandler;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoIridium.common.PackageConstant;
import com.swd.ljdw.protocol.protoIridium.common.PacketUtil;
import com.swd.ljdw.protocol.protoIridium.entity.ContentData;
import com.swd.ljdw.protocol.service.MQProducer;
import io.netty.channel.ChannelHandlerContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * 卫星模组上传内容数据处理
 *
 * @author ch
 * @since 2025/9/11
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class IridiumContentDataCommHandler extends AbstractCommHandler<ContentData> {


    private final MQProducer mQProducer;

    @Override
    protected Object process(ChannelHandlerContext ctx, ContentData msg) throws Exception {
        String imei = ctx.channel().attr(PackageConstant.IMEI_ATTR_KEY).get();
        Position position = PacketUtil.getPosition(msg, imei);
        log.info("卫星模组id:{}, imei:{},位置信息:{}", msg.getSatelliteId(), imei, JSON.toJSONString(position, true));
        // 定位数据发送网关数据解析模块
        mQProducer.sendPositionMsg(position);
        return null;
    }


}
