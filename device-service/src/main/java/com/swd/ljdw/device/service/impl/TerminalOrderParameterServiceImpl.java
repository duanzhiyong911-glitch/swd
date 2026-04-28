package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.device.entity.po.TerminalOrderParameter;
import com.swd.ljdw.device.mapper.core.TerminalOrderParameterDao;
import com.swd.ljdw.device.service.TerminalOrderParameterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author LSY
 * @since 2022/12/29
 */
@Service
public class TerminalOrderParameterServiceImpl implements TerminalOrderParameterService {
    @Autowired
    private TerminalOrderParameterDao terminalOrderParameterDao;
    @Override
    public List<TerminalOrderParameter> getByOrderId(Long orderId) {
        return terminalOrderParameterDao.getByOrderId(orderId);
    }

    @Override
    public List<TerminalOrderParameter> getParameterList(List<Long> orderIdList) {
        return terminalOrderParameterDao.getParameterList(orderIdList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.SUPPORTS)
    public void batchSave(List<TerminalOrderParameter> parameterList) {
        terminalOrderParameterDao.batchSave(parameterList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.SUPPORTS)
    public void delete(List<Long> deleteParameterIdList) {
        terminalOrderParameterDao.delete(deleteParameterIdList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.SUPPORTS)
    public void update(List<TerminalOrderParameter> updateParameterList) {
        terminalOrderParameterDao.update(updateParameterList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.SUPPORTS)
    public void deleteByOrderId(Long orderId) {
        terminalOrderParameterDao.deleteByOrderId(orderId);
    }
}
