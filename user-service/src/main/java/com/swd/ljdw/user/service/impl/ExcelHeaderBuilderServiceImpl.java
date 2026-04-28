package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.constant.translate.*;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.service.ExcelHeaderBuilderService;
import com.swd.ljdw.user.service.LanguageTransService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 设置excel的表头
 */
@Service
public class ExcelHeaderBuilderServiceImpl implements ExcelHeaderBuilderService {

    @Autowired
    private LanguageTransService languageTransService;

    @Override
    public String getUserTableHeaders(User user) {
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(UserTableHeaders.TRANS_TYPE, UserTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(UserTableHeaders.IMMEDIATE_SUPERIOR.getTransCode())).append("|0,0#")
                .append(translate.get(UserTableHeaders.CUSTOMER.getTransCode())).append("|1,0#")
                .append(translate.get(UserTableHeaders.ACCOUNT.getTransCode())).append("|2,0#")
                .append(translate.get(UserTableHeaders.CONTACT_PERSON.getTransCode())).append("|3,0#")
                .append(translate.get(UserTableHeaders.TELEPHONE.getTransCode())).append("|4,0#")
                .append(translate.get(UserTableHeaders.DEVICE_QUANTITY.getTransCode())).append("|5,0#");
        return tableHeaders.toString();
    }

    @Override
    public List<List<String>> getHistoryShareTableHeaders(TokenUser user) {
        Map<Integer, String> translate = languageTransService.translate(HistoryShareTableHeaders.TRANS_TYPE, HistoryShareTableHeaders.TRANS_CODE_LIST, user.getLang());
        List<List<String>> heaerList = new ArrayList<>(translate.size());
        heaerList.add(Collections.singletonList(translate.get(HistoryShareTableHeaders.NAME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(HistoryShareTableHeaders.IMEI.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(HistoryShareTableHeaders.START_TIME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(HistoryShareTableHeaders.END_TIME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(HistoryShareTableHeaders.STATUS.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(HistoryShareTableHeaders.CREATE_TIME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(HistoryShareTableHeaders.REMARK.getTransCode())));
        return heaerList;
    }


    @Override
    public String getDriverTableHeaders(TokenUser user) {
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(DriverTableHeaders.TRANS_TYPE, DriverTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders
                .append(translate.get(DriverTableHeaders.SERIAL_NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(DriverTableHeaders.DRIVER_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(DriverTableHeaders.ENT_NAME.getTransCode())).append("|2,0#")
                .append(translate.get(DriverTableHeaders.DRIVER_NUMBER.getTransCode())).append("|3,0#")
                .append(translate.get(DriverTableHeaders.CONTACT_INFORMATION.getTransCode())).append("|4,0#")
                .append(translate.get(DriverTableHeaders.EMAIL.getTransCode())).append("|5,0#")
                .append(translate.get(DriverTableHeaders.IC_NUMBER.getTransCode())).append("|6,0#")
                .append(translate.get(DriverTableHeaders.STAFF_ID.getTransCode())).append("|7,0#")
                .append(translate.get(DriverTableHeaders.TEAM.getTransCode())).append("|8,0#")
                .append(translate.get(DriverTableHeaders.REGION.getTransCode())).append("|9,0#")
                .append(translate.get(DriverTableHeaders.HUB.getTransCode())).append("|10,0#")
                .append(translate.get(DriverTableHeaders.REMARK.getTransCode())).append("|11,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getPunchDetailTableHeaders(TokenUser user) {
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 表头顺序固定
//        String[] titles = new String[]{
//                "Number",
//                "Driver Name",
//                "Card Number",
//                "Device Name",
//                "Device Belong Name",
//                "Punch Time",
//                "Punch Address"
//        };
//        Map<String, String> translate = languageTransService.translate(Arrays.asList(titles), lang);
        Map<Integer, String> translate = languageTransService.translate(DriverPunchTableHeaders.TRANS_TYPE, DriverPunchTableHeaders.TRANS_CODE_LIST, lang);
        tableHeaders.append(translate.get(DriverPunchTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(DriverPunchTableHeaders.DRIVER_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(DriverPunchTableHeaders.CARD_NUMBER.getTransCode())).append("|2,0#")
                .append(translate.get(DriverPunchTableHeaders.DEVICE_NAME.getTransCode())).append("|3,0#")
                .append(translate.get(DriverPunchTableHeaders.DEVICE_BELONG_NAME.getTransCode())).append("|4,0#")
                .append(translate.get(DriverPunchTableHeaders.PUNCH_TIME.getTransCode())).append("|5,0#")
                .append(translate.get(DriverPunchTableHeaders.PUNCH_ADDRESS.getTransCode())).append("|6,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getPunchStaTableHeaders(String lang) {
//        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(DriverPunchTableHeaders.TRANS_TYPE, DriverPunchTableHeaders.TRANS_CODE_LIST, lang);
        tableHeaders.append(translate.get(DriverPunchTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(DriverPunchTableHeaders.DRIVER_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(DriverPunchTableHeaders.CARD_NUMBER.getTransCode())).append("|2,0#")
                .append(translate.get(DriverPunchTableHeaders.DEVICE_NAME.getTransCode())).append("|3,0#")
                .append(translate.get(DriverPunchTableHeaders.DEVICE_BELONG_NAME.getTransCode())).append("|4,0#")
                .append(translate.get(DriverPunchTableHeaders.PUNCH_METHOD.getTransCode())).append("|5,0#")
                .append(translate.get(DriverPunchTableHeaders.PUNCH_STATUS.getTransCode())).append("|6,0#")
                .append(translate.get(DriverPunchTableHeaders.PUNCH_TIME.getTransCode())).append("|7,0#")
                .append(translate.get(DriverPunchTableHeaders.PUNCH_ADDRESS.getTransCode())).append("|8,0#")
                .append(translate.get(DriverPunchTableHeaders.WITHDRAWAL_METHOD.getTransCode())).append("|9,0#")
                .append(translate.get(DriverPunchTableHeaders.WITHDRAWAL_STATUS.getTransCode())).append("|10,0#")
                .append(translate.get(DriverPunchTableHeaders.WITHDRAWAL_TIME.getTransCode())).append("|11,0#")
                .append(translate.get(DriverPunchTableHeaders.WITHDRAWAL_ADDRESS.getTransCode())).append("|12,0#")
                .append(translate.get(DriverPunchTableHeaders.DURATION.getTransCode())).append("|13,0#")
                .append(translate.get(DriverPunchTableHeaders.DRIVING_MILEAGE.getTransCode())).append("|14,0#");
        return tableHeaders.toString();
    }



    @Override
    public List<List<String>> getDepartmentEmployeeHeaders(TokenUser user) {
        Map<Integer, String> translate = languageTransService.translate(DepartmentEmployeeHeaders.TRANS_TYPE, DepartmentEmployeeHeaders.TRANS_CODE_LIST, user.getLang());
        List<List<String>> heaerList = new ArrayList<>(translate.size());
        heaerList.add(Collections.singletonList(translate.get(DepartmentEmployeeHeaders.NICK_NAME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(DepartmentEmployeeHeaders.ROLE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(DepartmentEmployeeHeaders.USER_NAME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(DepartmentEmployeeHeaders.CREATE_TIME.getTransCode())));
        return heaerList;
    }

    @Override
    public List<List<String>> getEnterpriseInfoHeaders(TokenUser user) {
        Map<Integer, String> translate = languageTransService.translate(EnterpriseInfoHeaders.TRANS_TYPE, EnterpriseInfoHeaders.TRANS_CODE_LIST, user.getLang());
        List<List<String>> heaerList = new ArrayList<>(translate.size());
        heaerList.add(Collections.singletonList(translate.get(EnterpriseInfoHeaders.IMMEDIATE_SUPERIOR.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(EnterpriseInfoHeaders.ENT_NAME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(EnterpriseInfoHeaders.USER_NAME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(EnterpriseInfoHeaders.ENT_TYPE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(EnterpriseInfoHeaders.DEVICE_COUNT.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(EnterpriseInfoHeaders.LINK_MAN.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(EnterpriseInfoHeaders.PHONE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(EnterpriseInfoHeaders.CREATE_TIME.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(EnterpriseInfoHeaders.STATUS.getTransCode())));
        return heaerList;
    }

    @Override
    public String getSaasAccountInfoHeaders(String lang) {
        // 设置表头
        StringBuilder tableHeaders = new StringBuilder();
        String[] titles = new String[]{
                "Number",
                "Customer",
                "Account Balance",
                "Available Balance",
                "Frozen Balance"
        };
        Map<String, String> translate = languageTransService.translate(Arrays.asList(titles), lang);
        tableHeaders.append(translate.get(titles[0])).append("|0,0#")
                .append(translate.get(titles[1])).append("|1,0#")
                .append(translate.get(titles[2])).append("|2,0#")
                .append(translate.get(titles[3])).append("|3,0#")
                .append(translate.get(titles[4])).append("|4,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getSaasAccountInoutDetailHeaders(String lang) {
        // 设置表头
        StringBuilder tableHeaders = new StringBuilder();
        String[] titles = new String[]{
                "Number",
                "Inout Amount",
                "Balance",
                "Type",
                "Bus Trade No",
                "Time"
        };
        Map<String, String> translate = languageTransService.translate(Arrays.asList(titles), lang);
        tableHeaders.append(translate.get(titles[0])).append("|0,0#")
                .append(translate.get(titles[1])).append("|1,0#")
                .append(translate.get(titles[2])).append("|2,0#")
                .append(translate.get(titles[3])).append("|3,0#")
                .append(translate.get(titles[4])).append("|4,0#")
                .append(translate.get(titles[5])).append("|5,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getSaasProfitSharingDetailHeaders(String lang) {
        // 设置表头
        StringBuilder tableHeaders = new StringBuilder();
        String[] titles = new String[]{
                "Number",
                "Profit No",
                "Profit Amount",
                "Status",
                "Time",
                "Bus Trade No",
                "Pay User Belong Enterprise Name",
                "Order Amount"
        };
        Map<String, String> translate = languageTransService.translate(Arrays.asList(titles), lang);
        tableHeaders.append(translate.get(titles[0])).append("|0,0#")
                .append(translate.get(titles[1])).append("|1,0#")
                .append(translate.get(titles[2])).append("|2,0#")
                .append(translate.get(titles[3])).append("|3,0#")
                .append(translate.get(titles[4])).append("|4,0#")
                .append(translate.get(titles[5])).append("|5,0#")
                .append(translate.get(titles[6])).append("|6,0#")
                .append(translate.get(titles[7])).append("|7,0#");
        return tableHeaders.toString();
    }

    @Override
    public List<List<String>> getPointCardLogHeaders(TokenUser tokenUser) {
        Map<Integer, String> translate = languageTransService.translate(PointCardLogTableHeaders.TRANS_TYPE, PointCardLogTableHeaders.TRANS_CODE_LIST, tokenUser.getLang());
        List<List<String>> heaerList = new ArrayList<>(translate.size());
        heaerList.add(Collections.singletonList(translate.get(PointCardLogTableHeaders.POINT_CARD_TYPE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(PointCardLogTableHeaders.OPERATION_TYPE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(PointCardLogTableHeaders.OPERATOR.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(PointCardLogTableHeaders.TARGET_CUSTOMERS.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(PointCardLogTableHeaders.BUS_TRADE_NO.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(PointCardLogTableHeaders.IMEI.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(PointCardLogTableHeaders.TYPE_OF_INCOME_AND_EXPENDITURE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(PointCardLogTableHeaders.INCOME_AND_EXPENDITURE_DETAILS.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(PointCardLogTableHeaders.BALANCE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(PointCardLogTableHeaders.DATE.getTransCode())));
        heaerList.add(Collections.singletonList(translate.get(PointCardLogTableHeaders.REMARKS.getTransCode())));
        return heaerList;
    }

    @Override
    public String exportEnterpriseByParentIdHeaders(TokenUser user) {
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        Map<Integer, String> translate = languageTransService.translate(ExportEnterpriseByParentIdHeaders.TRANS_TYPE, ExportEnterpriseByParentIdHeaders.TRANS_CODE_LIST, user.getLang());
        tableHeaders.append(translate.get(ExportEnterpriseByParentIdHeaders.DIRECT_SUPERVISOR.getTransCode())).append("|0,0#")
                .append(translate.get(ExportEnterpriseByParentIdHeaders.CUSTOMER_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(ExportEnterpriseByParentIdHeaders.ACCOUNT.getTransCode())).append("|2,0#")
                .append(translate.get(ExportEnterpriseByParentIdHeaders.LINK_MAN.getTransCode())).append("|3,0#")
                .append(translate.get(ExportEnterpriseByParentIdHeaders.PHONE.getTransCode())).append("|4,0#")
                .append(translate.get(ExportEnterpriseByParentIdHeaders.DEVICE_COUNT.getTransCode())).append("|5,0#");
        return tableHeaders.toString();
    }

}
