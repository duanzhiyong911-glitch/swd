package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.pojo.TerminalStatus;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.RestingCharge;

import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.HashMap;

import static com.swd.ljdw.protocol.constant.LocationEumDef.Ext_Power_Percent;

@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class RestingChargeHandler extends AbstractCommHandler<RestingCharge> {


    @Override
    protected Object process(ChannelHandlerContext ctx, RestingCharge msg) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(JSON.toJSONString(msg));
        TerminalStatus terStatus = new TerminalStatus();
        terStatus.setImei(imei);
        HashMap<String, String> map = new HashMap<>();
        map.put(Ext_Power_Percent, String.valueOf(msg.getPercentageOfBattery()));
        terStatus.setExDataMap(map);
        ctx.fireUserEventTriggered(terStatus);
        return null;
    }


}
