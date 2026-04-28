package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.po.TerminalOrderParameter;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author LSY
 * @since 2022/12/29
 */
@Mapper
public interface TerminalOrderParameterDao {
    /**
     * 根据指令id获取指令参数列表
     * @param orderId 指令id
     * @return 指令参数列表
     */
    List<TerminalOrderParameter> getByOrderId(Long orderId);

    List<TerminalOrderParameter> getParameterList(@Param("orderIdList") List<Long> orderIdList);

    void batchSave(@Param("parameterList") List<TerminalOrderParameter> parameterList);

    void delete(List<Long> deleteParameterIdList);

    void update(List<TerminalOrderParameter> updateParameterList);

    void deleteByOrderId(Long orderId);
}
