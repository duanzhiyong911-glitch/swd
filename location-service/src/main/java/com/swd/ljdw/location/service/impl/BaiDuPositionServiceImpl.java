package com.swd.ljdw.location.service.impl;

import com.swd.ljdw.location.entity.po.BaiDuPosition;
import com.swd.ljdw.location.mapper.pos.BaiDuPositionDao;
import com.swd.ljdw.location.service.BaiDuPositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BaiDuPositionServiceImpl implements BaiDuPositionService {

    @Autowired
    private BaiDuPositionDao baiDuPositionDao;

    @Override
    @Transactional
    public void insert(BaiDuPosition baiDuPosition) throws Exception {
        int insert = baiDuPositionDao.insert(baiDuPosition);
        if (insert >= 1){
            return;
        }
        throw new Exception();
    }

    @Override
    public BaiDuPosition select(String imei) {
        return baiDuPositionDao.select(imei);
    }
}
