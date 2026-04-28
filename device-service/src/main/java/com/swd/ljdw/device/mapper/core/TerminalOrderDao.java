package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.dto.CopyOrderConfigReqDto;
import com.swd.ljdw.device.entity.dto.GetOrderConfigReqDto;
import com.swd.ljdw.device.entity.dto.mid.SendOrderDto;
import com.swd.ljdw.device.entity.po.TerminalOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * @author LSY
 * @since 2022/12/29
 */
@Mapper
public interface TerminalOrderDao {
    /**
     * 根据设备型号查询指令列表
     * @param machineTypeId 设备型号
     * @param orderTypeList 指令类型列表
     * @return 指令列表
     */
    List<TerminalOrder> getOrderList(@Param("machineTypeId") Integer machineTypeId, @Param("orderTypeList") List<Integer> orderTypeList);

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
     * @return 是否支持，返回1则代表支持
     */
    Integer isSupport(@Param("carId") Long carId, @Param("orderId") Long orderId);

    SendOrderDto getOrderById(@Param("carId") Long carId, @Param("orderId") Long orderId);

    Long getOrderConfigCount(@Param("dto") GetOrderConfigReqDto dto);

    List<TerminalOrder> getOrderConfigPage(@Param("param")GetOrderConfigReqDto dto,@Param("offset") int offset,@Param("pageSize") int pageSize);

    List<TerminalOrder> getNotMatchOrderList(@Param("param") CopyOrderConfigReqDto dto);

    void batchSave(@Param("orderList") List<TerminalOrder> orderList);

    TerminalOrder getById(Long orderId);

    void update(TerminalOrder terminalOrder);

    void deleteById(Long orderId);

    List<TerminalOrder> getByOrderIds(@Param("orderIds") List<Long> orderIds);

    List<TerminalOrder> getByMachineTypeId(@Param("machineTypeId")Integer machineTypeId);
}
