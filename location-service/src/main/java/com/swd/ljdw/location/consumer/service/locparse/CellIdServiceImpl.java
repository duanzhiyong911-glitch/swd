package com.swd.ljdw.location.consumer.service.locparse;

import com.swd.ljdw.location.entity.dto.comsumer.CellId;
import com.swd.ljdw.location.mapper.loc.CellIdDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author LSY
 * @since 2023/3/23
 */
@Service
public class CellIdServiceImpl implements CellIdService{
    @Autowired
    private CellIdDao cellIdDao;

    @Override
    public CellId queryByParam(Map<String, Integer> params) {
        return cellIdDao.queryByParam(params);
    }

    @Async
    @Override
    public void insert(CellId cellId) {
        cellIdDao.insert(cellId);
    }

    @Async
    @Override
    public void update(CellId cellId) {
        cellIdDao.update(cellId);
    }
}
