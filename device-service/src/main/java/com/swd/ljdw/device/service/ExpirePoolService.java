package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.CarBaseResDto;
import com.swd.ljdw.device.entity.po.ExpirePool;
import com.swd.ljdw.device.entity.pojo.vo.MachineDataViewVo;

import java.util.List;
import java.util.Set;

public interface ExpirePoolService {

    List<ExpirePool> getList(CommonBaseReq req);

    Integer getListCount(CommonBaseReq req);

    ExpirePool selectById(Long carId);

    Integer getExpireCarsCount(Long userId);

    /**
     * 列表查询
     * @param req 请求参数
     * @return List<CarBaseResDto>
     */
    List<CarBaseResDto> selectExpireCars(CommonBaseReq req);

    void deleteById(Long carId);

    void removeByIds(List<Long> carIds);

    /**
     * 首页设备过期，即将过期
     *
     * @param tokenUser   用户
     * @param entId       组织id
     * @param expiredType 到期类型
     *
     * @return MachineDataViewVo
     */
    MachineDataViewVo machineDataView(TokenUser tokenUser, Long entId, Integer expiredType);

    void insertBatch(List<ExpirePool> expirePools);

    /**
     * 批量更新
     * @author saiuna
     * @Date: 2021/6/22  15:04
     */
    void addOrUpdateBatch(List<ExpirePool> expirePools);

    List<ExpirePool> selectByIds(List<Long> carIds);

    void delByImeiList(List<String> imeiList);

    void delByImeiStr(String imeiStr);

    Boolean existsInCarExpireDays(Long entId, String parentLink, String updateTime, Set<Integer> carExpireDays);

    List<ExpirePool> pageListByEntAndUpdateTime(Long entId, String parentLink, String updateTime, int pageIndex, int pageSize, Set<Integer> carExpireDays);

    void addOrUpdateBatchNew(List<ExpirePool> expirePools);
}

