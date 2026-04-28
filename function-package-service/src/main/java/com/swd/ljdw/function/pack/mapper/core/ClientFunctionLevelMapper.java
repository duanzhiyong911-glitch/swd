package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionLevel;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @ClassName ClientFunctionLevelDao
 * @Author wuyz
 * @Date 2023/4/10 15:07
 **/
public interface ClientFunctionLevelMapper extends BaseMapper<ClientFunctionLevel> {

    /**
     * 根据功能编码获取设备功能参数（定位间隔，轨迹可查范围）
     * @param carId  设备id
     * @param funcId 功能id
     * @param time   时间
     * @return ClientFunctionLevel
     */
    List<ClientFunctionLevel> getFuncParamByFuncCode(@Param("carId") Long carId, @Param("funcId") Long funcId, @Param("time") String time);

    List<ClientFunctionLevel> getAllAvailableLevel(@Param("utc") Date utc, @Param("carId") Long carId, @Param("funcId") Long funcId);

    void batchInsert(@Param("carId") Long carId, @Param("funcId") Long funcId, @Param("list") List<ClientFunctionLevel> levels);
}
