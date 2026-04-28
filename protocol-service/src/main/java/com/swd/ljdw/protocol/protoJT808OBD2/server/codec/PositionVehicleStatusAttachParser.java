package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.util.BitOperator;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;

/**
 * @author LSY
 * @since 2022/11/14
 */
public class PositionVehicleStatusAttachParser {
    private static final int STATUS_NUM =  10;

    private static final int SECURE_STATE_INDEX = 0;
    private static final int DOOR_STATE_INDEX = SECURE_STATE_INDEX + 1;
    private static final int LOCK_STATE_INDEX = DOOR_STATE_INDEX + 1;
    private static final int WINDOWS_STATE_INDEX = LOCK_STATE_INDEX + 1;
    private static final int LIGHT_STATE_INDEX = WINDOWS_STATE_INDEX + 1;
    private static final int SWITCH_A_STATE_INDEX = LIGHT_STATE_INDEX + 1;
    private static final int SWITCH_B_STATE_INDEX = SWITCH_A_STATE_INDEX + 1;

    private static final Map<Integer, BiFunction<AttachInfo, Position, Position>> ATTACH_FUNCTION = new HashMap<>();
    private static final BiFunction<AttachInfo, Position, Position> DEFAULT_FUNCTION = (attachInfo, position) -> position;

    private static final int BYTE_BITS = 8;

    private static final int VALID = 1;

    private static final short GEARS_MASK = 0b11110000;

    static {
        ATTACH_FUNCTION.put(SECURE_STATE_INDEX, PositionVehicleStatusAttachParser::parseSecureState);
        ATTACH_FUNCTION.put(SWITCH_B_STATE_INDEX, PositionVehicleStatusAttachParser::parseSwitchBState);
    }

    public static BiFunction<AttachInfo, Position, Position> getFunction(Integer attachId) {
        return ATTACH_FUNCTION.getOrDefault(attachId, DEFAULT_FUNCTION);
    }

    public static Position parse(AttachInfo attachInfo, Position position) {
        for (int index = SECURE_STATE_INDEX; index < STATUS_NUM; index++) {
            position = getFunction(index).apply(attachInfo, position);
        }
        return position;
    }

    private static Position parseSecureState(AttachInfo attachInfo, Position position) {
        byte[] infoData = attachInfo.getInfoData();
        ByteBuf byteBuf = null;
        try {
            byteBuf = Unpooled.copiedBuffer(infoData);
            short mask = byteBuf.getUnsignedByte(SECURE_STATE_INDEX);
            for (int index = 0; index < BYTE_BITS; index++) {
                int valid = BitOperator.getBitAt(mask, index);
                if (valid == VALID) {
                    short value = byteBuf.getUnsignedByte(SECURE_STATE_INDEX + STATUS_NUM);
                    int bit = BitOperator.getBitAt(value, index);
                    SecureState secureState = SecureState.getByIndex(index);
                    if (Objects.nonNull(secureState)) {
                        position.getExDataMap().put(secureState.getExData(), bit == VALID ? secureState.getSetValue() : secureState.getNotSetValue());
                    }
                }
            }
        } finally {
            ReferenceCountUtil.release(byteBuf);
        }
        return position;
    }

    private enum SecureState {
        FOOT_BRAKE(2, LocationEumDef.EXT_FOOT_BRAKE, LocationEumDef.EXT_FOOT_BRAKE_ON, LocationEumDef.EXT_FOOT_BRAKE_OFF),
        HAND_BRAKE(4, LocationEumDef.EXT_HAND_BRAKE, LocationEumDef.EXT_HAND_BRAKE_ON, LocationEumDef.EXT_HAND_BRAKE_OFF);

        private final int index;
        private final String exData;

        private final String setValue;

        private final String notSetValue;

        SecureState(int index, String exData, String setValue, String notSetValue) {
            this.index = index;
            this.exData = exData;
            this.setValue = setValue;
            this.notSetValue = notSetValue;
        }

        public int getIndex() {
            return index;
        }

        public String getExData() {
            return exData;
        }

        public String getSetValue() {
            return setValue;
        }

        public String getNotSetValue() {
            return notSetValue;
        }

        private static SecureState getByIndex(int index) {
            for (SecureState value : SecureState.values()) {
                if (value.getIndex() == index) {
                    return value;
                }
            }
            return null;
        }
    }

    private static Position parseSwitchBState(AttachInfo attachInfo, Position position) {
        byte[] infoData = attachInfo.getInfoData();
        ByteBuf byteBuf = null;
        try {
            byteBuf = Unpooled.copiedBuffer(infoData);
            short mask = byteBuf.getUnsignedByte(SWITCH_B_STATE_INDEX);
            if ((mask & GEARS_MASK) == GEARS_MASK) {
                short value = byteBuf.getUnsignedByte(SWITCH_B_STATE_INDEX + STATUS_NUM);
                int gearValue = value & GEARS_MASK;
                Gear gear = Gear.getByValue(gearValue);
                if (Objects.nonNull(gear)) {
                    position.getExDataMap().put(LocationEumDef.EXT_GEAR, gear.getGear());
                }
            }
        } finally {
            ReferenceCountUtil.release(byteBuf);
        }
        return position;
    }

    private enum Gear {
        P(0x00,  LocationEumDef.EXT_GEAR_P),
        R(0x10, LocationEumDef.EXT_GEAR_R),
        N(0x20, LocationEumDef.EXT_GEAR_N),
        D(0x30, LocationEumDef.EXT_GEAR_D),
        GEAR_1(0x40, LocationEumDef.EXT_GEAR_1),
        GEAR_2(0x50, LocationEumDef.EXT_GEAR_2),
        GEAR_3(0x60, LocationEumDef.EXT_GEAR_3),
        GEAR_4(0x70, LocationEumDef.EXT_GEAR_4),
        GEAR_5(0x80, LocationEumDef.EXT_GEAR_5),
        GEAR_6(0x90, LocationEumDef.EXT_GEAR_6),
        M(0xA0, LocationEumDef.EXT_GEAR_M),
        S(0xB0, LocationEumDef.EXT_GEAR_S);

        private int value;
        private String gear;

        Gear(int value, String gear) {
            this.value = value;
            this.gear = gear;
        }

        public int getValue() {
            return value;
        }

        public String getGear() {
            return gear;
        }

        private static Gear getByValue(int value) {
            for (Gear gear : Gear.values()) {
                if (gear.value == value) {
                    return gear;
                }
            }
            return null;
        }
    }
}
