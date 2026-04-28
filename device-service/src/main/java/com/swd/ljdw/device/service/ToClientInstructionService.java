package com.swd.ljdw.device.service;


import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.device.entity.dto.ToClientInstructionDto;
import com.swd.ljdw.device.entity.dto.ToClientOrderLogReqDto;
import com.swd.ljdw.device.entity.pojo.vo.*;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/12 11:09
 */
public interface ToClientInstructionService {

    /**
     * 获取设备开关机状态
     * @param imei imei号
     * @return map
     */
    ToClientOnlineStateVo getCarOnlineState(String imei);

    /**
     * 下发指令
     * @param instructionDto 指令入参
     * @return ToClientSerNoVo
     */
    ToClientSerNoVo sendInstruction(ToClientInstructionDto instructionDto);

    /**
     * 轮循指令结果
     * @param serNO 序列号
     * @param controlType 指令类型
     * @return ToClientInstructionVo 指令返参
     */
    ToClientInstructionVo pollInstructionResult(String serNO, Integer controlType);

    /**
     * 获取指令记录
     * @param carId 车辆id
     * @param orderValue 指令名称
     * @return ToClientInstructionLogVo 指令记录返参
     */
    ToClientInstructionLogVo getInstructionList(Long carId, String orderValue);

    /**
     * 获取上传间隔可设置范围
     * @param carId 车辆id
     * @return ToClientPointDurationVo
     */
    ToClientPointDurationVo getPointDuration(Long carId);

    /**
     * 获取断油电状态
     * @param imei imei号
     * @return ToClientPoilStatusVo
     */
    ToClientPoilStatusVo getPoilStatus(String imei);

    /**
     * 搜索和查询指令记录
     *
     * @param userToken
     * @param params
     * @return
     */
    PageVO<ToClientInstructionOrderLogVo> getList(TokenUser userToken, ToClientOrderLogReqDto params);

    /**
     * 获取设防/撤防状态
     * @param imei imei号
     * @return ClientDefenceStatusVo
     */
    ClientDefenceStatusVo getDefenceStatus(String imei);

}
