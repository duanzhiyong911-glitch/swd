package com.swd.ljdw.device.constant;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.*;

/**
 *
 * @Author wangyi
 * @Date 2024-09-24
 */
@Getter
public enum CarTypeEnum {
    MARKERS(CarTypeConstant.MARKERS, 472),
    PERSONAGE(CarTypeConstant.PERSONAGE, 451),
    CAR(CarTypeConstant.CAR, 452),
    MOTORCYCLE(CarTypeConstant.MOTORCYCLE, 453),
    PICKUP_TRUCK(CarTypeConstant.PICKUP_TRUCK, 454),
    TRUCK(CarTypeConstant.TRUCK, 455),
    BUS(CarTypeConstant.BUS, 456),
    AGITATOR_TRUCK(CarTypeConstant.AGITATOR_TRUCK, 457),
    TAXI(CarTypeConstant.TAXI, 458),
    POLICE_CAR(CarTypeConstant.POLICE_CAR, 459),
    AGRICULTURAL_MACHINERY(CarTypeConstant.AGRICULTURAL_MACHINERY, 460),
    SHIP(CarTypeConstant.SHIP, 461),
    TRAIN(CarTypeConstant.TRAIN, 462),
    LOADER(CarTypeConstant.LOADER, 463),
    EXCAVATOR(CarTypeConstant.EXCAVATOR, 464),
    PET(CarTypeConstant.PET, 465),
    BICYCLE(CarTypeConstant.BICYCLE, 467),
    ELECTRIC_VEHICLE(CarTypeConstant.ELECTRIC_VEHICLE, 468),
    CAT(CarTypeConstant.CAT, 470),
    DOG(CarTypeConstant.DOG, 469),
    LIVESTOCK(CarTypeConstant.LIVESTOCK, 471),
    SCOOTER(CarTypeConstant.SCOOTER, 4731);

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (CarTypeEnum value : CarTypeEnum.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer type;
    private final Integer transCode;

    CarTypeEnum(Integer type, Integer transCode) {
        this.type = type;
        this.transCode = transCode;
    }

    public static Map<Integer, String> getTypeDescMap(Map<Integer, String> transMap) {
        Map<Integer, String> typeDescMap = new HashMap<>(transMap.size());
        for (CarTypeEnum value : CarTypeEnum.values()) {
            typeDescMap.put(value.getType(), transMap.get(value.getTransCode()));
        }
        return typeDescMap;
    }
}