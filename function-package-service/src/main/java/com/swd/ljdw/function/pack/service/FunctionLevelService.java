package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionLevel;

import java.util.Date;
import java.util.List;

/**
 * @ClassName ClientFunctionLevelService
 * @Author wuyz
 * @Date 2023/4/10 15:05
 **/
public interface FunctionLevelService extends IService<ClientFunctionLevel> {

    /**
     * 根据功能编码获取设备功能参数（定位间隔，轨迹可查范围）
     * @param carId  设备id
     * @param funcId 功能id
     * @param time   时间
     * @return ClientFunctionLevel
     */
    List<ClientFunctionLevel> getFuncParamByFuncCode(Long carId, Long funcId, String time);

    /**
     * 获取可用等机型功能
     * @param carFunction
     * @return
     */
    List<ClientFunctionLevel> getAllAvailableLevel(Long carId, Long funcId);

    void batchInsert(Long carId, Long funcId, List<ClientFunctionLevel> levels);

    void updateExpTime(Long id, Date expTime);

}
