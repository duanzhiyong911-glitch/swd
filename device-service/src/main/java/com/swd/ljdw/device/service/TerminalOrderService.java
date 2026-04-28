package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.dto.CopyOrderConfigReqDto;
import com.swd.ljdw.device.entity.dto.GetOrderConfigReqDto;
import com.swd.ljdw.device.entity.dto.mid.SendOrderDto;
import com.swd.ljdw.device.entity.po.TerminalOrder;

import java.util.List;

/**
 * @author LSY
 * @since 2022/12/29
 */
public interface TerminalOrderService {

    /**
     * 根据设备型号查询指令列表
     * @param machineTypeId 设备型号
     * @return 指令列表
     */
    List<TerminalOrder> getNormalOrderList(Integer machineTypeId);

    /**
     * 根据设备型号查询录音指令
     * @param machineTypeId 设备型号
     * @return 录音指令
     */
    TerminalOrder getVoiceOrder(Integer machineTypeId);

    /**
     * 根据指令id查询指令白话文模板
     * @param orderId 指令id
     * @return 指令白话文模板
     */
    String getTemplateByOrderId(Long orderId);

    /**
     * 根据指令id获取用于查询指令日志的参数
     * @param orderId 指令id
     * @return 用于查询指令日志的参数
     */
    String getOrderLogKey(Long orderId);

    /**
     * 指定设备是否支持指定指令
     * @param carId 设备id
     * @param orderId 指令id
     * @return 是否支持
     */
    boolean isSupport(Long carId, Long orderId);

    SendOrderDto getOrderById(Long carId, Long orderId);

    Long getOrderConfigCount(GetOrderConfigReqDto dto);

    List<TerminalOrder> getOrderConfigPage(GetOrderConfigReqDto dto, int offset, int pageSize);

    List<TerminalOrder> getNotMatchOrderList(CopyOrderConfigReqDto dto);

    void batchSave(List<TerminalOrder> orderList);

    TerminalOrder getByOrderId(Long orderId);

    List<TerminalOrder> getByOrderIds(List<Long> orderId);

    void update(TerminalOrder terminalOrder);

    void deleteById(Long orderId);

    List<TerminalOrder> getByMachineTypeId(Integer machineTypeId);
}
