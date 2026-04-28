package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;


import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;

import java.util.Objects;

/**
 * @author Eric
 * @since 2022/11/8
 */
public class PositionBSDAlarmParser {
    /** 报警ID */
    private static final int ALARM_ID_INDEX = 0;
    private static final int ALARM_ID_LENGTH = 4;
    /** 标示状态 */
    private static final int FLAG_INDEX = ALARM_ID_INDEX + ALARM_ID_LENGTH;
    private static final int FLAG_LENGTH = 1;
    /** 报警/事件类型 */
    private static final int TYPE_INDEX = FLAG_INDEX + FLAG_LENGTH;
    private static final int TYPE_LENGTH = 1;
    /** 车速 */
    private static final int SPEED_INDEX = TYPE_INDEX + TYPE_LENGTH;
    private static final int SPEED_LENGTH = 1;
    /** 高程 */
    private static final int ALTITUDE_INDEX = SPEED_INDEX + SPEED_LENGTH;
    private static final int ALTITUDE_LENGTH = 2;
    /** 纬度 */
    private static final int LAT_INDEX = ALTITUDE_INDEX + ALTITUDE_LENGTH;
    private static final int LAT_LENGTH = 4;
    /** 经度 */
    private static final int LON_INDEX = LAT_INDEX + LAT_LENGTH;
    private static final int LON_LENGTH = 4;
    /** 日期时间 YY-MM-DD-hh-mm-ss（GMT+8 时间） */
    private static final int DATE_INDEX = LON_INDEX + LON_LENGTH;
    private static final int DATE_LENGTH = 6;
    /** 车辆状态 */
    private static final int STATUS_INDEX = DATE_INDEX + DATE_LENGTH;
    private static final int STATUS_LENGTH = 2;
    /** 报警标识号 */
    private static final int ALARM_IDENTITY_INDEX = STATUS_INDEX + STATUS_LENGTH;
    private static final int ALARM_IDENTITY_LENGTH = 16;

    public static Position parse(AttachInfo attachInfo, Position position, Terminal typeByImei) {
        byte[] infoData = attachInfo.getInfoData();

        ByteBuf byteBuf = null;
        try {
            byteBuf = Unpooled.copiedBuffer(infoData);
            short type = byteBuf.getUnsignedByte(TYPE_INDEX);
            BSDAlarmType dsmAlarmType = BSDAlarmType.getByType(type);
            if (Objects.nonNull(dsmAlarmType)) {
                int alarmType = dsmAlarmType.getAlarmType();
                position.getAlarmSet().add(alarmType);
                String alarmIdentity = ByteBufUtil.hexDump(byteBuf, ALARM_IDENTITY_INDEX, ALARM_IDENTITY_LENGTH);
                // 报警标识，用于下发指令   协议那里写着报警标识号
                position.getExDataMap().put(LocationEumDef.EXT_BSD_ALARM_IDENTITY + alarmType, alarmIdentity);
                // 附件批次号，用于下发指令和保存告警时关联附件批次
                position.getExDataMap().put(LocationEumDef.EXT_BSD_ALARM_ATTACH_ID + alarmIdentity, StringUtil.getUUID().replaceAll("-",""));
            }
        } finally {
            ReferenceCountUtil.release(byteBuf);
        }

        return position;
    }

    private enum BSDAlarmType {
        /** 后方接近报警 */
        RAA((short)0x01, AlarmTypeConstant.ALARM_TYPE_REAR_APPROACH_ALARM),
        /** 左侧后方接近报警 */
        LRPA((short) 0x02, AlarmTypeConstant.ALARM_TYPE_LEFT_REAR_PROXIMITY_ALARM),
        /** 右侧后方接近报警 */
        RRPA((short) 0x03, AlarmTypeConstant.ALARM_TYPE_RIGHT_REAR_PROXIMITY_ALARM);

        private short type;
        private int alarmType;

        public short getType() {
            return type;
        }

        public int getAlarmType() {
            return alarmType;
        }

        BSDAlarmType(short type, int alarmType) {
            this.type = type;
            this.alarmType = alarmType;
        }

        private static BSDAlarmType getByType(short type) {
            for (BSDAlarmType value : BSDAlarmType.values()) {
                if (value.type == type) {
                    return value;
                }
            }
            return null;
        }
    }
}

