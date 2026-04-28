package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.po.CarImport;
import com.swd.ljdw.device.entity.pojo.query.CarImportReq;

import java.util.List;
import java.util.Map;

/**
 *
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
public interface CarImportService {


    /**
     * 获取 列表
     *
     * @author saiuna
     * @date 2021-01-29 21:51:02
     */
    List<CarImport> getList(Map<String, Object> params);

    Integer getListCount(Map<String, Object> params);

    void update(CarImport carImport);

    CarImport selectById(Long importId);

    void insert(CarImport carImport);

    /**
     * 批量删除
     * @author saiuna
     * @date 2021-01-29 21:51:02
     */
    void removeByIds(List<Long> importIds);

    void handleAndSave(CarImport carImport);

    void asyncHandleAndSave(CarImport carImport);

    IPage<CarImport> getList(TokenUser tokenUser, CarImportReq req);

    Long getImportCount(TokenUser tokenUser, CarImportReq req);

    CarImport get(Long importId);
}

