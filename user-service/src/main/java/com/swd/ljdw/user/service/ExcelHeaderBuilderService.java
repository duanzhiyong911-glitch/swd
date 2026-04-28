package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.pojo.*;

import java.util.List;

public interface ExcelHeaderBuilderService {

    /**
     * 用户导出
     */
    String getUserTableHeaders(User user);

    List<List<String>> getHistoryShareTableHeaders(TokenUser user);
    /**
     * 司机管理列表导出表头
     */
    String getDriverTableHeaders(TokenUser user);


    /**
     * 打卡明细导出表头
     */
    String getPunchDetailTableHeaders(TokenUser user);

    /**
     * 打卡汇总导出表头
     */
    String getPunchStaTableHeaders(String lang);


    List<List<String>> getDepartmentEmployeeHeaders(TokenUser user);

    List<List<String>> getEnterpriseInfoHeaders(TokenUser user);

    /**
     * saas账户信息导出表头
     */
    String getSaasAccountInfoHeaders(String lang);

    /**
     * saas收支明细导出表头
     */
    String getSaasAccountInoutDetailHeaders(String lang);

    /**
     * saas分账详单导出表头
     */
    String getSaasProfitSharingDetailHeaders(String lang);

    List<List<String>> getPointCardLogHeaders(TokenUser tokenUser);

    String exportEnterpriseByParentIdHeaders(TokenUser user);
}
