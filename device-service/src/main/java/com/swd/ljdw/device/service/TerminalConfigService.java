package com.swd.ljdw.device.service;


import com.swd.ljdw.device.entity.dto.req.TerminalConfigReqDto;
import com.swd.ljdw.device.entity.dto.res.TerminalConfigResDto;

/**
 * @author LSY
 * @since 2023/6/13
 */
public interface TerminalConfigService {
    /**
     * 根据车辆id获取终端配置
     * @param carId 车辆id
     * @return 终端配置
     */
    TerminalConfigResDto getTerminalConfig(Long carId);

    /**
     * 设置终端配置
     * @param terminalConfig 终端配置
     */
    void updateTerminalConfig(TerminalConfigReqDto terminalConfig);
}
