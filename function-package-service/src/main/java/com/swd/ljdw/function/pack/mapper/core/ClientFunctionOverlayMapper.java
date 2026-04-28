package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionOverlay;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientVoiceBalanceVo;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @ClassName ClientFunctionOverlayDao
 * @Author wuyz
 * @Date 2023/4/6 16:10
 **/
public interface ClientFunctionOverlayMapper extends BaseMapper<ClientFunctionOverlay> {

    /**
     * 获取录音余额（普通和高清）
     * @param carId    车辆id
     * @param funcId   功能id
     * @param time     时间
     * @return ClientVoiceBalanceVo
     */
    ClientVoiceBalanceVo getVoiceBalance(@Param("carId") Long carId, @Param("funcId") Long funcId, @Param("time") String time);

    /**
     * 获取拥有无限录音的叠加功能
     * @param carId    车辆id
     * @param funcId   功能id
     * @param time     时间
     * @return ClientVoiceBalanceVo
     */
    ClientVoiceBalanceVo getUnlimitedFunctionByCarFuncId(@Param("carId") Long carId, @Param("funcId") Long funcId, @Param("time") String time);

    /**
     * 获取可用的录音
     * @param carId    车辆id
     * @param funcId   功能id
     * @param time     时间
     * @return ClientVoiceBalanceVo
     */
    List<ClientVoiceBalanceVo> getAvailableVoices(@Param("carId") Long carId, @Param("funcId") Long funcId, @Param("time") String time);

    /**
     * 获取所有可用叠加型
     * @param utc
     * @param carFuncId
     * @return
     */
    List<ClientFunctionOverlay> getAllAvailableVoiceBalance(@Param("utc") Date utc, @Param("carId") Long carId, @Param("funcId") Long funcId);

    void batchInsert(@Param("carId") Long carId, @Param("funcId") Long funcId, @Param("list") List<ClientFunctionOverlay> voiceBalance);
}
