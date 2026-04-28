package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.pojo.vo.label.TempHumidStatisticsVo;

import java.util.List;

public interface ExcelHeaderBuilderService {

    /**
     * ACC统计详单表头
     * @param user
     * @param carDto
     * @param startTime
     * @param endTime
     * @return
     */
    String getAccStaDetailTableHeaders(TokenUser user, String startTime, String endTime, Long sum);

    List<List<String>> getCarMaintenanceTableHeaders(TokenUser user, String mileageUnit);

    /**
     * 设备列表导出
     */
    String getComplexListTableHeaders(UserDto user, Boolean containsGroupName);

    /**
     * 离线统计导出表头
     */
    String getOfflineStaTableHeaders(String lang);

    /**
     * 静止统计导出表头
     */
    String getStaticStatisticsHeaders(TokenUser user);

    List<List<String>> getDistributorDeviceHeaders(TokenUser tokenUser, List<String> fieldNames);

    List<List<String>> getServiceProviderDeviceHeaders(TokenUser tokenUser);

    List<List<String>> getGovernmentEnterpriseDeviceHeaders(TokenUser tokenUser);

    List<List<String>> getFleetExpiredCarInfoHeaders(TokenUser tokenUser);
    
    String getTempHumidHisHeaders(TokenUser user, TempHumidStatisticsVo data, String startTime, String endTime);

    String getLoadReportHeaders(String lang, String speedUnit);

    String exportCarByParentIdHeaders(TokenUser tokenUser);

    String getSupervisorRelatedDeviceHeaders(String lang);
}
