package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionOverlay;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientVoiceBalanceVo;

import java.util.Date;
import java.util.List;

/**
 * @ClassName ClientFunctionOverlayService
 * @Author wuyz
 * @Date 2023/4/6 10:51
 **/
public interface FunctionOverlayService extends IService<ClientFunctionOverlay> {

    /**
     * 获取录音余额（普通和高清）
     *
     * @param carId  车辆id
     * @param funcId 功能id
     * @param time   时间
     * @return ClientVoiceBalanceVo
     */
    ClientVoiceBalanceVo getVoiceBalance(Long carId, Long funcId, String time);

    /**
     * 扣减录音时长
     * @param voiceUsedTime     录音可用时间
     * @param utcNowTime        UTC
     * @param functionOverlayId 叠加型功能id
     * @return Integer
     */
    Integer updateVoiceTime(Long voiceUsedTime, Date utcNowTime, Long functionOverlayId);

    /**
     * 获取拥有无限录音的叠加功能
     *
     * @param carId  车辆id
     * @param funcId 功能id
     * @param time   时间
     * @return Boolean
     */
    Boolean validVoiceUnlimited(Long carId, Long funcId, String time);

    /**
     * 获取拥有无限录音的叠加功能
     * @param carFuncId 车辆功能id
     * @param time      时间
     * @return ClientVoiceBalanceVo
     */
    ClientVoiceBalanceVo getUnlimitedFunctionByCarFuncId(Long carId, Long funcId, String time);

    /**
     * 获取可用的录音
     *
     * @param carId  车辆id
     * @param funcId 功能id
     * @param time   时间
     * @return ClientVoiceBalanceVo
     */
    List<ClientVoiceBalanceVo> getAvailableVoices(Long carId, Long funcId, String time);

    /**
     * 获取所有可用叠加型
     * @param carFunction
     * @return
     */
    List<ClientFunctionOverlay> getAllAvailableVoiceBalance(Long carId, Long funcId);

    void batchInsert(Long carId, Long funcId, List<ClientFunctionOverlay> voiceBalance);

    void updateExpTime(Long id, Date expTime);

}
