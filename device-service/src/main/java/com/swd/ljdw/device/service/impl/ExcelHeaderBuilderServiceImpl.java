package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.commons.constant.ParameterConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.constant.fleet.FleetExpiredCarInfoHeaders;
import com.swd.ljdw.device.constant.translate.*;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.pojo.vo.label.TempHumidStatisticsVo;
import com.swd.ljdw.device.service.ExcelHeaderBuilderService;
import com.swd.ljdw.device.service.LanguageTransService;
import com.swd.ljdw.commons.util.DateTimeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 设置excel的表头
 */
@Service
public class ExcelHeaderBuilderServiceImpl implements ExcelHeaderBuilderService {

    @Autowired
    private LanguageTransService languageTransService;

    @Override
    public String getAccStaDetailTableHeaders(TokenUser user, String startTime, String endTime, Long sum) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, user.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());
        Map<Integer, String> translate = languageTransService.translate(AccStaDetailTableHeaders.TRANS_TYPE, AccStaDetailTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders
                .append(translate.get(AccStaDetailTableHeaders.ACC_STATISTICS.getTransCode())).append("|0,7;")
                .append(" ").append(translate.get(AccStaDetailTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,7;")
                .append(" ").append(translate.get(AccStaDetailTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,7;")
                .append(translate.get(AccStaDetailTableHeaders.CUMULATIVE_OPENING_TIME.getTransCode())).append("：").append(sum / 60).append(" min").append("|0,7;")

                .append(translate.get(AccStaDetailTableHeaders.NUMBER.getTransCode())).append("|0,0#")

                .append(translate.get(AccStaDetailTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(AccStaDetailTableHeaders.IMEI.getTransCode())).append("|2,0#")

                .append("ACC ").append(translate.get(AccStaDetailTableHeaders.STATUS.getTransCode())).append("|3,0#")
                .append(translate.get(AccStaDetailTableHeaders.START_TIME.getTransCode())).append("|4,0#")
                .append(translate.get(AccStaDetailTableHeaders.END_TIME.getTransCode())).append("|5,0#")
                .append(translate.get(AccStaDetailTableHeaders.RUNNING_TIME.getTransCode())).append("|6,0#")
                .append(translate.get(AccStaDetailTableHeaders.ADDRESS.getTransCode())).append("|7,0#");
        return tableHeaders.toString();
    }

    @Override
    public List<List<String>> getCarMaintenanceTableHeaders(TokenUser user, String mileageUnit) {
        Map<Integer, String> translate = languageTransService.translate(CarMaintenanceTableHeaders.TRANS_TYPE, CarMaintenanceTableHeaders.TRANS_CODE_LIST, user.getLang());
        List<List<String>> heaerList = new ArrayList<>(translate.size());
        heaerList.add(Collections.singletonList(translate.get(CarMaintenanceTableHeaders.DEVICE_NAME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(CarMaintenanceTableHeaders.CUSTOMER.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(CarMaintenanceTableHeaders.IMEI.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(CarMaintenanceTableHeaders.NEXT_MAINTENANCE_MILEAGE.getTransCode()) + mileageUnit));
        heaerList.add(Collections.singletonList(translate.get(CarMaintenanceTableHeaders.NEXT_MAINTENANCE_TIME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(CarMaintenanceTableHeaders.CURRENT_MILEAGE.getTransCode()) + mileageUnit));
        heaerList.add(Collections.singletonList(translate.get(CarMaintenanceTableHeaders.UPDATE_TIME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(CarMaintenanceTableHeaders.CREATE_TIME.getTransCode())));
        return heaerList;
    }

    @Override
    public String getComplexListTableHeaders(UserDto user, Boolean containsGroupName) {
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        // 表头顺序固定
        List<String> titles;
        //普通用户
        Integer userType = user.getUserType();
        if (userType.equals(UserConstant.ACCOUNT_USER)) {
            titles = Arrays.asList("Number", "Device", "IMEI", "CarNO", "SIM Card","Iccid", "Status", "Model", "Platform Due", "Active Time");
        } else {
            titles = Arrays.asList("Number", "Owner", "Device", "IMEI", "CarNO", "SIM Card","Iccid", "Status", "Model", "Ex-Factory Date", "User Due",
                    "Platform Due", "Sale Time", "Active Time");
        }
        if (containsGroupName) {
            titles.add(ParameterConstant.Group_Name);
        }
        Map<Integer, String> translate = languageTransService.translate(ComplexListTableHeaders.TRANS_TYPE, ComplexListTableHeaders.TRANS_CODE_LIST, lang);
        if (userType.equals(UserConstant.ACCOUNT_USER)) {
            tableHeaders.append(translate.get(ComplexListTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                    .append(translate.get(ComplexListTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                    .append(translate.get(ComplexListTableHeaders.IMEI.getTransCode())).append("|2,0#")
                    .append(translate.get(ComplexListTableHeaders.CAR_NO.getTransCode())).append("|3,0#")
                    .append(translate.get(ComplexListTableHeaders.SIM_CARD.getTransCode())).append("|4,0#")
                    .append(translate.get(ComplexListTableHeaders.ICCID.getTransCode())).append("|5,0#")
                    .append(translate.get(ComplexListTableHeaders.STATUS.getTransCode())).append("|6,0#")
                    .append(translate.get(ComplexListTableHeaders.MACHINE_TYPE.getTransCode())).append("|7,0#")
                    .append(translate.get(ComplexListTableHeaders.PLATFORM_DUE.getTransCode())).append("|8,0#")
                    .append(translate.get(ComplexListTableHeaders.ACTIVE_TIME.getTransCode())).append("|9,0#");
            if (containsGroupName) {
                tableHeaders.append(translate.get(ComplexListTableHeaders.GROUP_NAME.getTransCode())).append("|10,0#");
            }
        } else {
            tableHeaders.append(translate.get(ComplexListTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                    .append(translate.get(ComplexListTableHeaders.CUSTOMER.getTransCode())).append("|1,0#")
                    .append(translate.get(ComplexListTableHeaders.DEVICE_NAME.getTransCode())).append("|2,0#")
                    .append(translate.get(ComplexListTableHeaders.IMEI.getTransCode())).append("|3,0#")
                    .append(translate.get(ComplexListTableHeaders.CAR_NO.getTransCode())).append("|4,0#")
                    .append(translate.get(ComplexListTableHeaders.SIM_CARD.getTransCode())).append("|5,0#")
                    .append(translate.get(ComplexListTableHeaders.ICCID.getTransCode())).append("|6,0#")
                    .append(translate.get(ComplexListTableHeaders.STATUS.getTransCode())).append("|7,0#")
                    .append(translate.get(ComplexListTableHeaders.MACHINE_TYPE.getTransCode())).append("|8,0#")
                    .append(translate.get(ComplexListTableHeaders.IMPORT_TIME.getTransCode())).append("|9,0#")
                    .append(translate.get(ComplexListTableHeaders.SERVICE_DUE.getTransCode())).append("|10,0#")
                    .append(translate.get(ComplexListTableHeaders.PLATFORM_DUE.getTransCode())).append("|11,0#")
                    .append(translate.get(ComplexListTableHeaders.SALE_TIME.getTransCode())).append("|12,0#")
                    .append(translate.get(ComplexListTableHeaders.ACTIVE_TIME.getTransCode())).append("|13,0#");
            if (containsGroupName) {
                tableHeaders.append(translate.get(ComplexListTableHeaders.GROUP_NAME.getTransCode())).append("|15,0#");
            }
        }
        return tableHeaders.toString();
    }

    @Override
    public String getOfflineStaTableHeaders(String lang) {
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(OfflineStaTableHeaders.TRANS_TYPE, OfflineStaTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(OfflineStaTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(OfflineStaTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(OfflineStaTableHeaders.CUSTOMER.getTransCode())).append("|2,0#")
                .append(translate.get(OfflineStaTableHeaders.IMEI.getTransCode())).append("|3,0#")
                .append(translate.get(OfflineStaTableHeaders.SIM_CARD.getTransCode())).append("|4,0#")
                .append(translate.get(OfflineStaTableHeaders.MODEL.getTransCode())).append("|5,0#")
                .append(translate.get(OfflineStaTableHeaders.PLATFORM_EXPIRATION_TIME.getTransCode())).append("|6,0#")
                .append(translate.get(OfflineStaTableHeaders.USER_EXPIRATION_TIME.getTransCode())).append("|7,0#")
                .append(translate.get(OfflineStaTableHeaders.CUR_LONG_TIME.getTransCode())).append("|8,0#")
                .append(translate.get(OfflineStaTableHeaders.OFFLINE_START_TIME.getTransCode())).append("|9,0#")
                .append(translate.get(OfflineStaTableHeaders.OFFLINE_DURATION.getTransCode())).append("|10,0#")
                .append(translate.get(OfflineStaTableHeaders.PLACE.getTransCode())).append("|11,0#");


        return tableHeaders.toString();
    }

    @Override
    public String getStaticStatisticsHeaders(TokenUser user) {
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(StaticStatisticsHeaders.TRANS_TYPE, StaticStatisticsHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(StaticStatisticsHeaders.SERIAL_NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(StaticStatisticsHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(StaticStatisticsHeaders.IMEI.getTransCode())).append("|2,0#")
                .append(translate.get(StaticStatisticsHeaders.CUSTOMER.getTransCode())).append("|3,0#")
                .append(translate.get(StaticStatisticsHeaders.STATIC_START_TIME.getTransCode())).append("|4,0#")
                .append(translate.get(StaticStatisticsHeaders.STATIC_DURATION.getTransCode())).append("|5,0#")
                .append(translate.get(StaticStatisticsHeaders.ADDRESS.getTransCode())).append("|6,0#");

        return tableHeaders.toString();
    }

    @Override
    public List<List<String>> getDistributorDeviceHeaders(TokenUser tokenUser, List<String> fieldNames) {
        Map<Integer, String> translate = languageTransService.translate(DistributorDeviceHeaders.TRANS_TYPE, DistributorDeviceHeaders.TRANS_CODE_LIST, tokenUser.getLang());
        List<List<String>> heaerList = new ArrayList<>(fieldNames.size());
        for (String fieldName : fieldNames) {
            DistributorDeviceHeaders header = DistributorDeviceHeaders.getByFieldName(fieldName);
            heaerList.add(Collections.singletonList(translate.get(header.getTransCode())));
        }
        return heaerList;
    }

    @Override
    public List<List<String>> getServiceProviderDeviceHeaders(TokenUser tokenUser) {
        Map<Integer, String> translate = languageTransService.translate(ServiceProviderDeviceHeaders.TRANS_TYPE, ServiceProviderDeviceHeaders.TRANS_CODE_LIST, tokenUser.getLang());
        List<List<String>> heaerList = new ArrayList<>(translate.size());
        heaerList.add(Collections.singletonList(translate.get(ServiceProviderDeviceHeaders.MACHINE_NAME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(ServiceProviderDeviceHeaders.IMEI.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(ServiceProviderDeviceHeaders.MACHINE_TYPE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(ServiceProviderDeviceHeaders.PACKAGE_STATE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(ServiceProviderDeviceHeaders.STATE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(ServiceProviderDeviceHeaders.BOUND_PHONE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(ServiceProviderDeviceHeaders.GROUP_NAME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(ServiceProviderDeviceHeaders.ACTIVE_TIME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(ServiceProviderDeviceHeaders.EXPIRE_TIME.getTransCode())));
        return heaerList;
    }

    @Override
    public List<List<String>> getGovernmentEnterpriseDeviceHeaders(TokenUser tokenUser) {
        Map<Integer, String> translate = languageTransService.translate(GovernmentEnterpriseDeviceHeaders.TRANS_TYPE, GovernmentEnterpriseDeviceHeaders.TRANS_CODE_LIST, tokenUser.getLang());
        List<List<String>> heaerList = new ArrayList<>(translate.size());
        heaerList.add(Collections.singletonList(translate.get(GovernmentEnterpriseDeviceHeaders.MACHINE_NAME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(GovernmentEnterpriseDeviceHeaders.IMEI.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(GovernmentEnterpriseDeviceHeaders.MACHINE_TYPE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(GovernmentEnterpriseDeviceHeaders.CAR_NO.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(GovernmentEnterpriseDeviceHeaders.MILEAGE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(GovernmentEnterpriseDeviceHeaders.FUEL_CONSUMPTION.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(GovernmentEnterpriseDeviceHeaders.SIM_NO.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(GovernmentEnterpriseDeviceHeaders.SERVICE_VER.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(GovernmentEnterpriseDeviceHeaders.STATE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(GovernmentEnterpriseDeviceHeaders.GROUP_NAME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(GovernmentEnterpriseDeviceHeaders.ACTIVE_TIME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(GovernmentEnterpriseDeviceHeaders.EXPIRE_TIME.getTransCode())));
        return heaerList;
    }

    @Override
    public List<List<String>> getFleetExpiredCarInfoHeaders(TokenUser tokenUser) {
        Map<Integer, String> translate = languageTransService.translate(FleetExpiredCarInfoHeaders.TRANS_TYPE, FleetExpiredCarInfoHeaders.TRANS_CODE_LIST, tokenUser.getLang());
        List<List<String>> heaerList = new ArrayList<>(translate.size());
        heaerList.add(Collections.singletonList(translate.get(FleetExpiredCarInfoHeaders.EXPIRED_DEVICE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(FleetExpiredCarInfoHeaders.STATISTICAL_DEADLINE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(FleetExpiredCarInfoHeaders.SERIAL_NUMBER.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(FleetExpiredCarInfoHeaders.DEVICE_NAME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(FleetExpiredCarInfoHeaders.IMEI.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(FleetExpiredCarInfoHeaders.MODEL.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(FleetExpiredCarInfoHeaders.EXPIRE_DATE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(FleetExpiredCarInfoHeaders.EXPIRED.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(FleetExpiredCarInfoHeaders.CUSTOMER.getTransCode())));
        return heaerList;
    }
    
    @Override
    public String getTempHumidHisHeaders(TokenUser user, TempHumidStatisticsVo data, String startTime, String endTime) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        
        // 表头顺序固定
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT ,TempHumidHisTableHeaders.TRANS_CODE_LIST, lang);
        
        startTime = DateTimeUtil.convertUtc0ToLocalTime(startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(endTime, timeZoneSecond, user.getTimeScale());
        
        tableHeaders.append(translate.get(TempHumidHisTableHeaders.TEMP_AND_HUMIDITY_DYNAMICS.getTransCode())).append("|0,7;");
        tableHeaders.append(translate.get(TempHumidHisTableHeaders.STATISTICS_DATE.getTransCode())).append(": ").append(startTime).append("~").append(endTime).append("|0,7;");
        tableHeaders.append(translate.get(TempHumidHisTableHeaders.TABULATION_TIME.getTransCode())).append(": ").append(DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale())).append("|0,7;");
        tableHeaders.append(translate.get(TempHumidHisTableHeaders.DEVICE_NAME.getTransCode())).append(": ").append(data.getDeviceName()).append("|0,7;");
        tableHeaders.append(translate.get(TempHumidHisTableHeaders.MAXIMUM_TEMPERATURE.getTransCode())).append(": ").append(integer2Divide100String(data.getTempMax())).append("℃；")
                .append(translate.get(TempHumidHisTableHeaders.MINIMUM_TEMPERATURE.getTransCode())).append(": ").append(integer2Divide100String(data.getTempMin())).append("℃；")
                .append(translate.get(TempHumidHisTableHeaders.MAXIMUM_HUMIDITY.getTransCode())).append(": ").append(integer2Divide100String(data.getHumidMax())).append("%；")
                .append(translate.get(TempHumidHisTableHeaders.MINIMUM_HUMIDITY.getTransCode())).append(": ").append(integer2Divide100String(data.getHumidMin())).append("%")
                .append("|0,7;");
        tableHeaders.append(translate.get(TempHumidHisTableHeaders.NUMBER.getTransCode())).append("|0,0#");
        tableHeaders.append(translate.get(TempHumidHisTableHeaders.TEMPERATURE.getTransCode())).append("(℃)").append("|1,0#");
        tableHeaders.append(translate.get(TempHumidHisTableHeaders.TEMPERATURE.getTransCode())).append("1(℃)").append("|2,0#");
        tableHeaders.append(translate.get(TempHumidHisTableHeaders.TEMPERATURE.getTransCode())).append("2(℃)").append("|3,0#");
        tableHeaders.append(translate.get(TempHumidHisTableHeaders.TEMPERATURE.getTransCode())).append("3(℃)").append("|4,0#");
        tableHeaders.append(translate.get(TempHumidHisTableHeaders.HUMIDITY.getTransCode())).append("(%)").append("|5,0#");
        tableHeaders.append(translate.get(TempHumidHisTableHeaders.TIME.getTransCode())).append("|6,0#");
        tableHeaders.append(translate.get(TempHumidHisTableHeaders.ADDRESS.getTransCode())).append("|7,0#");
        
        return tableHeaders.toString();
    }

    @Override
    public String exportCarByParentIdHeaders(TokenUser tokenUser) {
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        Map<Integer, String> translate = languageTransService.translate(ExportCarByParentIdHeaders.TRANS_TYPE, ExportCarByParentIdHeaders.TRANS_CODE_LIST, tokenUser.getLang());
        tableHeaders.append(translate.get(ExportCarByParentIdHeaders.MACHINE_NAME.getTransCode())).append("|0,0#")
                .append(translate.get(ExportCarByParentIdHeaders.IMEI.getTransCode())).append("|1,0#")
                .append(translate.get(ExportCarByParentIdHeaders.CAR_NO.getTransCode())).append("|2,0#")
                .append(translate.get(ExportCarByParentIdHeaders.SIM_NO.getTransCode())).append("|3,0#")
                .append(translate.get(ExportCarByParentIdHeaders.STATE.getTransCode())).append("|4,0#")
                .append(translate.get(ExportCarByParentIdHeaders.MACHINE_TYPE.getTransCode())).append("|5,0#")
                .append(translate.get(ExportCarByParentIdHeaders.JOIN_TIME.getTransCode())).append("|6,0#")
                .append(translate.get(ExportCarByParentIdHeaders.CUSTOMER_EXPIRED_TIME.getTransCode())).append("|7,0#")
                .append(translate.get(ExportCarByParentIdHeaders.EXPIRE_TIME.getTransCode())).append("|8,0#")
                .append(translate.get(ExportCarByParentIdHeaders.SALE_TIME.getTransCode())).append("|9,0#")
                .append(translate.get(ExportCarByParentIdHeaders.ACTIVE_TIME.getTransCode())).append("|10,0#");
        return tableHeaders.toString();
    }

    /**
     * 将int型数据除以100转换为String类型
     *
     * @param value
     * @return
     */
    private String integer2Divide100String(Integer value) {
        return new BigDecimal(value).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP).toString();
    }

    @Override
    public String getLoadReportHeaders(String lang,String speedUnit) {
        Map<Integer, String> translate = languageTransService.translate(HeavyDutyTableHeaders.TRANS_TYPE,HeavyDutyTableHeaders.TRANS_CODE_LIST, lang);
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        tableHeaders.append(translate.get(HeavyDutyTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(HeavyDutyTableHeaders.LOAD.getTransCode())).append("(t)").append("|1,0#")
                .append(translate.get(HeavyDutyTableHeaders.SPEED.getTransCode())).append("("+speedUnit+")").append("|2,0#")
                .append(translate.get(HeavyDutyTableHeaders.TIME.getTransCode())).append("|3,0#")
                .append(translate.get(HeavyDutyTableHeaders.ADDRESS.getTransCode())).append("|4,0#");

        return tableHeaders.toString();
    }

    @Override
    public String getSupervisorRelatedDeviceHeaders(String lang) {
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(SupervisorRelatedDeviceHeaders.TRANS_TYPE, SupervisorRelatedDeviceHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(SupervisorRelatedDeviceHeaders.DEVICE_NAME.getTransCode())).append("|0,0#")
                .append(translate.get(SupervisorRelatedDeviceHeaders.IMEI.getTransCode())).append("|1,0#")
                .append(translate.get(SupervisorRelatedDeviceHeaders.MACHINE_TYPE.getTransCode())).append("|2,0#");

        return tableHeaders.toString();
    }

}
