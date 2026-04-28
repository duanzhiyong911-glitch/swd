package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.po.TerminalOrderParameter;

import java.util.List;

/**
 * @author LSY
 * @since 2022/12/29
 */
public interface TerminalOrderParameterService {
    /**
     * 根据指令id获取指令参数列表
     * @param orderId 指令id
     * @return 指令参数列表
     */
    List<TerminalOrderParameter> getByOrderId(Long orderId);

    List<TerminalOrderParameter> getParameterList(List<Long> orderIdList);

    void batchSave(List<TerminalOrderParameter> parameterList);

    void delete(List<Long> deleteParameterIdList);

    void update(List<TerminalOrderParameter> updateParameterList);

    void deleteByOrderId(Long orderId);

}
