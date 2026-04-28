package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.CarImportDetailReqDto;
import com.swd.ljdw.device.entity.dto.CarImportDetailResDto;
import com.swd.ljdw.device.entity.po.CarImportDetail;
import java.util.List;
import java.util.Map;

/**
 *
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
public interface CarImportDetailService {

    /**
     * 获取数量
     * @param params 参数
     * @return Integer
     */
    Integer getListCount(Map<String, Object> params);


    void update(CarImportDetail carImportDetail);

    CarImportDetail selectById(Long importId);

    void insert(CarImportDetail carImportDetail);

    /**
     * 批量删除
     * @author saiuna
     * @date 2021-01-29 21:51:02
     */
    void removeByIds(List<Long> importIds);


    void insertBatch(List<CarImportDetail> collect);

    IPage<CarImportDetailResDto> getList(TokenUser tokenUser, CarImportDetailReqDto req);
}

