package com.swd.ljdw.location.service.impl;

import com.swd.ljdw.location.entity.po.PositionTotalArchiveLog;
import com.swd.ljdw.location.mapper.loc.PositionTotalArchiveLogDao;
import com.swd.ljdw.location.service.PositionTotalArchiveLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description 总里程修改日志
 * @Author ZCone
 * @Since 2022/10/22 14:52
 */
@Service
public class PositionTotalArchiveLogServiceImpl implements PositionTotalArchiveLogService {

    @Autowired
    private PositionTotalArchiveLogDao positionTotalArchiveLogDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(PositionTotalArchiveLog positionTotalArchiveLog) {
        positionTotalArchiveLogDao.insert(positionTotalArchiveLog);
    }

    @Override
    public void update(PositionTotalArchiveLog positionTotalArchiveLog) {
        positionTotalArchiveLogDao.update(positionTotalArchiveLog);
    }

    @Override
    public PositionTotalArchiveLog getByImei(String imei) {
        return positionTotalArchiveLogDao.getByImei(imei);
    }

    @Override
    public Integer getCount(String imei) {
        return positionTotalArchiveLogDao.getCount(imei);
    }

    @Override
    public List<PositionTotalArchiveLog> getList(String imei, Integer pageIndex, Integer pageSize) {
        Map<String, Object> params = new HashMap<>();
        params.put("imei", imei);
        params.put("offset", (pageIndex - 1) * pageSize);
        params.put("pageSize", pageSize);
        return positionTotalArchiveLogDao.getList(params);
    }

}
