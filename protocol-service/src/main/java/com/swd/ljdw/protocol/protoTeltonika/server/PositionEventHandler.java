package com.swd.ljdw.protocol.protoTeltonika.server;

import com.swd.ljdw.protocol.common.ServerHandlerBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoTeltonika.constant.TeltonikaConstant;
import com.swd.ljdw.protocol.protoTeltonika.entity.TeltonikaPosition;
import com.swd.ljdw.protocol.protoTeltonika.entity.TeltonikaPositionEvent;
import com.swd.ljdw.protocol.service.MQProducer;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.swd.ljdw.protocol.protoTeltonika.constant.TeltonikaConstant.TELTONIKA_IMEI_ATTR_KEY;

@Component("positionEventHandlerTeltonika")
@ChannelHandler.Sharable
public class PositionEventHandler extends ServerHandlerBase {

    @Autowired
    MQProducer mqProducer;

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof TeltonikaPositionEvent){
            TeltonikaPositionEvent teltonikaPositionEvent = (TeltonikaPositionEvent) evt;
            List<TeltonikaPosition> teltonikaPositions = teltonikaPositionEvent.getTeltonikaPositions();
            if (!ObjectUtils.isEmpty(teltonikaPositions)){
                List<Position> positionList = new ArrayList<>();
                copyProperties(teltonikaPositions,positionList,ctx);
                positionList.forEach(p -> mqProducer.sendPositionMsg(p));
            }
        }
        ctx.fireUserEventTriggered(evt);
    }

    void copyProperties(List<TeltonikaPosition> teltonikaPositions,List<Position> positionList,ChannelHandlerContext ctx){
        for (TeltonikaPosition t : teltonikaPositions){
            Position position = new Position();
            BeanUtils.copyProperties(t,position);
            Integer accStatus;
            Map<String, String> exDataMap = position.getExDataMap();
            Map<String, Object> attributes = t.getAttributes();
            if (t.getSpeed() == 0){
                accStatus = (Boolean)attributes.get(TeltonikaConstant.KEY_IGNITION) == true ? 1 : 0;
            }else {
                accStatus = (Boolean)attributes.get(TeltonikaConstant.KEY_IGNITION) == true ? 2 : 0;
            }
            exDataMap.put(LocationEumDef.Ext_Acc_Status,String.valueOf(accStatus));
            // 外部电压
            if (Objects.nonNull(attributes.get(TeltonikaConstant.KEY_POWER))){
                exDataMap.put(LocationEumDef.Ext_Voltage,String.valueOf(attributes.get(TeltonikaConstant.KEY_POWER)));
            }
            // 电量白分比
            if (Objects.nonNull(attributes.get(TeltonikaConstant.KEY_BATTERY_LEVEL))){
                exDataMap.put(LocationEumDef.Ext_Power_Percent,String.valueOf(attributes.get(TeltonikaConstant.KEY_BATTERY_LEVEL)));
            }
//            String door = t.getAttributes().get(TeltonikaConstant.KEY_DOOR).toString();
//            String fuel = t.getAttributes().get(TeltonikaConstant.KEY_FUEL_LEVEL).toString();
//            exDataMap.put(LocationEumDef.Ext_Oil_Volum,fuel);
            position.setPointType(LocationEumDef.POINT_TYPE_GPS);
            position.setImei(ctx.channel().attr(TELTONIKA_IMEI_ATTR_KEY).get());
            positionList.add(position);
        }
    }

}
