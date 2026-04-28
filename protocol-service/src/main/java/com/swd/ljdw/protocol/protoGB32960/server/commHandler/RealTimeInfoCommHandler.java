package com.swd.ljdw.protocol.protoGB32960.server.commHandler;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoGB32960.common.PackageConstant;
import com.swd.ljdw.protocol.protoGB32960.entity.LocationData;
import com.swd.ljdw.protocol.protoGB32960.entity.RealTimeInfoMsg;
import com.swd.ljdw.protocol.protoGB32960.entity.VehicleData;
import com.swd.ljdw.protocol.protoQG.common.enums.PointedStatus;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import static com.swd.ljdw.protocol.protoGB32960.common.PackageConstant.DATA_UNIT_ATTR_KEY;
import static com.swd.ljdw.protocol.protoGB32960.common.PackageConstant.RESP_FLAG_ATTR_KEY;

/**
 * 实时信息上报命令处理器
 *
 * @author ch
 * @since 2025/9/11
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class RealTimeInfoCommHandler extends AbstractCommHandler<RealTimeInfoMsg> {


    private final MQProducer mQProducer;

    @Override
    protected Object process(ChannelHandlerContext ctx, RealTimeInfoMsg msg) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();

        Position position = getPosition(msg, imei);
        //定位数据发送网关数据解析模块
        mQProducer.sendPositionMsg(position);
        log.info("imei:{},位置信息:{}", imei, JSON.toJSONString(position, true));

        // 保存数据单元, 用于后续数据响应回复组包
        ByteBuf data = ctx.channel().attr(DATA_UNIT_ATTR_KEY).get();
        // 设置数据单元为null
        ctx.channel().attr(DATA_UNIT_ATTR_KEY).set(null);
        // 设置应答标识
        ctx.channel().attr(RESP_FLAG_ATTR_KEY).set(Unpooled.buffer(PackageConstant.RESPONSE_FLAG_LENGTH).writeByte(PackageConstant.RESPONSE_SUCCESS));

        return Unpooled.buffer(data.readableBytes()).writeBytes(data);
    }

    private static Position getPosition(RealTimeInfoMsg msg, String imei) {
        Position position = new Position();
        position.setPointType(LocationEumDef.POINT_TYPE_UNKNOWN);
        position.setImei(imei);
        String dataCollectionTime = msg.getDataCollectionTime();
        LocalDateTime localDateTime = LocalDateTime.parse(dataCollectionTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        String utcDateTime = DateTimeUtil.convertUTC8StringToUTCString(dataCollectionTime);
        // PointDt utc时区
        position.setPointDt(utcDateTime);
        // longtime utc+8时区
        position.setLongTime(localDateTime.toInstant(PacketShare.UTC8).toEpochMilli());
        // 设置方向,默认0
        position.setDir(0);
        LocationData locationData = msg.getLocationData();
        int locationStatus = locationData.getLocationStatus();
        // 是否已定位
        position.setIsPointed(PointedStatus.isPointed(locationStatus == 0 ? 1 : 0));
        if (position.getIsPointed()) {
            position.setPointType(LocationEumDef.POINT_TYPE_GPS);
        }

        position.setLon(locationData.getLongitude());
        position.setLat(locationData.getLatitude());
        VehicleData vehicleData = msg.getVehicleData();

        // acc状态
        int vehicleStatus = vehicleData.getVehicleStatus();
        if (vehicleStatus == LocationEumDef.Acc_On_Stop) {
            position.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop.toString());
        } else {
            position.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off.toString());
        }
        // 设置电压
        position.getExDataMap().put(LocationEumDef.Ext_Voltage, vehicleData.getTotalVoltage() + "");
        position.setSpeed(Double.valueOf(vehicleData.getSpeed()).intValue());
        return position;
    }

}
