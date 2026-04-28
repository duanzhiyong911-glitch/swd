package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.AbbreviatedErrorType;
import com.swd.ljdw.device.constant.OrderType;
import com.swd.ljdw.device.entity.dto.CopyOrderConfigReqDto;
import com.swd.ljdw.device.entity.dto.GetOrderConfigReqDto;
import com.swd.ljdw.device.entity.dto.mid.SendOrderDto;
import com.swd.ljdw.device.entity.po.TerminalOrder;
import com.swd.ljdw.device.mapper.core.TerminalOrderDao;
import com.swd.ljdw.device.service.TerminalOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2022/12/29
 */
@Service
public class TerminalOrderServiceImpl implements TerminalOrderService {
    @Autowired
    private TerminalOrderDao terminalOrderDao;

    @Override
    public List<TerminalOrder> getNormalOrderList(Integer machineTypeId) {
        return terminalOrderDao.getOrderList(machineTypeId, OrderType.NORMAL_ORDER_VALUE_LIST);
    }

    @Override
    public List<TerminalOrder> getByMachineTypeId(Integer machineTypeId) {
        return terminalOrderDao.getByMachineTypeId(machineTypeId);
    }


    @Override
    public TerminalOrder getVoiceOrder(Integer machineTypeId) {
        List<TerminalOrder> orderList = terminalOrderDao.getOrderList(machineTypeId, OrderType.VOICE_ORDER_VALUE_LIST);
        if (orderList.size() > 1) {
            throw new BaseException(AbbreviatedErrorType.BUSINESS_DATA_ERROR);
        }
        return CollectionUtils.isEmpty(orderList) ? null : orderList.get(0);
    }

    @Override
    public String getTemplateByOrderId(Long orderId) {
        return terminalOrderDao.getTemplateByOrderId(orderId);
    }

    @Override
    public String getOrderLogKey(Long orderId) {
        return terminalOrderDao.getOrderLogKey(orderId);
    }

    @Override
    public boolean isSupport(Long carId, Long orderId) {
        return Objects.nonNull(terminalOrderDao.isSupport(carId, orderId));
    }

    @Override
    public SendOrderDto getOrderById(Long carId, Long orderId) {
        return terminalOrderDao.getOrderById(carId, orderId);
    }

    @Override
    public Long getOrderConfigCount(GetOrderConfigReqDto dto) {
        return terminalOrderDao.getOrderConfigCount(dto);
    }

    @Override
    public List<TerminalOrder> getOrderConfigPage(GetOrderConfigReqDto dto, int offset, int pageSize) {
        return terminalOrderDao.getOrderConfigPage(dto, offset, pageSize);
    }

    @Override
    public List<TerminalOrder> getNotMatchOrderList(CopyOrderConfigReqDto dto) {
        return terminalOrderDao.getNotMatchOrderList(dto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.SUPPORTS)
    public void batchSave(List<TerminalOrder> orderList) {
        terminalOrderDao.batchSave(orderList);
    }

    @Override
    public TerminalOrder getByOrderId(Long orderId) {
        return terminalOrderDao.getById(orderId);
    }

    @Override
    public List<TerminalOrder> getByOrderIds(List<Long> orderIds) {
        return terminalOrderDao.getByOrderIds(orderIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.SUPPORTS)
    public void update(TerminalOrder terminalOrder) {
        terminalOrderDao.update(terminalOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.SUPPORTS)
    public void deleteById(Long orderId) {
        terminalOrderDao.deleteById(orderId);
    }
}
