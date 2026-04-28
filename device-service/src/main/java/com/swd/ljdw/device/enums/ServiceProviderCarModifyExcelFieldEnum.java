package com.swd.ljdw.device.enums;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.AbbreviatedErrorType;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum ServiceProviderCarModifyExcelFieldEnum {
    IMEI("设备号（IMEI）", "IMEI", "imei"),
    SIM_NO("SIM卡号", "Sim No", "simNO"),
    CAR_NO("车牌号", "Car No", "carNO"),
    MACHINE_NAME("设备名称", "Machine Name", "machineName"),
    REMARK("设备备注", "Remark", "remark"),
    DRIVER_NAME("联系人", "Driver Name", "driverName");

    private String cn;
    private String en;
    private String field;


    ServiceProviderCarModifyExcelFieldEnum(String cn, String en, String field) {
        this.cn = cn;
        this.en = en;
        this.field = field;
    }

    public static String getField(String value){
        for (ServiceProviderCarModifyExcelFieldEnum carModifyExcelFieldEnum : values()) {
            if(carModifyExcelFieldEnum.getCn().equals(value) || carModifyExcelFieldEnum.getEn().equals(value)){
                return carModifyExcelFieldEnum.getField();
            }
        }
        return null;
    }

    // 检查格式是否正确
    public static void check(String[] carFields) {
        ServiceProviderCarModifyExcelFieldEnum[] values = values();
        int len = values.length;
        if(len != carFields.length){
            throw new BaseException(AbbreviatedErrorType.UPLOAD_FILE_ERROR);
        }

        List<String> distinctFields = Arrays.asList(carFields).stream().distinct().collect(Collectors.toList());
        for (ServiceProviderCarModifyExcelFieldEnum item : values()) {
            if(!distinctFields.contains(item.getCn())
                && !distinctFields.contains(item.getEn())){
                throw new BaseException(AbbreviatedErrorType.UPLOAD_FILE_ERROR);
            }
        }

    }

    public String getCn() {
        return cn;
    }

    public void setCn(String cn) {
        this.cn = cn;
    }

    public String getEn() {
        return en;
    }

    public void setEn(String en) {
        this.en = en;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }
}
