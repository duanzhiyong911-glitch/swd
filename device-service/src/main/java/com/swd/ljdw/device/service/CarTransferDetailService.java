package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.CarTransferDetailReqDto;
import com.swd.ljdw.device.entity.po.CarTransferDetail;
import java.util.List;
import java.util.Map;

/**
 *
 *
 * @author saiuna
 * @date 2021-01-22 20:33:20
 */
public interface CarTransferDetailService {

    Integer getListCount(Map<String, Object> params);

    void update(CarTransferDetail carTransferDetail);

    CarTransferDetail selectById(Long tranferId);

    void insert(CarTransferDetail carTransferDetail);

    /**
     * 批量删除
     * @author saiuna
     * @date 2021-01-22 20:33:20
     */
    void removeByIds(List<Long> tranferIds);

    void insertBatch(List<CarTransferDetail> collect);

    IPage<CarTransferDetail> getList(TokenUser tokenUser, CarTransferDetailReqDto req);
}

