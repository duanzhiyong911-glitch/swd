package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.device.RemoteUpdateSassCarVersionDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.res.GetCarVersionResDto;
import com.swd.ljdw.device.entity.dto.res.GetCarVersionStatisticsResDto;
import com.swd.ljdw.device.entity.po.SaasCarVersion;

import java.util.List;
import java.util.Map;

/**
 * @author zcone
 */
public interface SaasCarVersionService extends IService<SaasCarVersion> {
    SaasCarVersion getByCarId(Long carId);

    GetCarVersionResDto getCarVersion(TokenUser tokenUser, Long carId);

    List<SaasCarVersion> getByImeis(List<String> imeiList);

    List<SaasCarVersion> getByCarIds(List<Long> carIds);

    void del(Long carId);

    void updateSassCarVersionId(RemoteUpdateSassCarVersionDto dto);

    void updateOrSaveSaasCarVersion(List<Long> carIdList, Long versionId, Integer liftTime, Long betweenSecond);

    void updateOrSaveSaasCarVersion(List<Long> carIdList, Long versionId, Integer liftTime, Long betweenSecond, Map<Long, String> carIdImeiMap, Integer status, Integer deleteStatus);

    GetCarVersionStatisticsResDto getCarVersionStatistics();

    @Deprecated
    void delByImeiList(List<String> imeiList);

    @Deprecated
    void delByImeiStr(String imeiStr);

    void updateByWrapper(LambdaUpdateWrapper<SaasCarVersion> updateWrapper);

    void delByCarIds(List<Long> carIds);
}
