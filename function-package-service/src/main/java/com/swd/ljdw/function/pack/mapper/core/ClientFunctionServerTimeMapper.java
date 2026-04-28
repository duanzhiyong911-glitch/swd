package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionServerTime;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * @ClassName ClientFunctionServerTimeDao
 * @Author wuyz
 * @Date 2023/6/15 17:21
 **/
@Mapper
public interface ClientFunctionServerTimeMapper extends BaseMapper<ClientFunctionServerTime> {

    /**
     * 通过用户id和功能id查询服务时间
     * @param carId 设备id
     * @param funcId 功能id
     * @return ClientFunctionServerTime
     */
    List<ClientFunctionServerTime> selectByDeviceId(@Param("carId") Long carId, @Param("funcId") Long funcId);

    Long selectServiceExpire(@Param("carId") Long carId, @Param("funcId") Long funcId, @Param("dateTime") String dateTime);

    /**
     * 查找在服务有效期内的设备id
     * @param carIds 设备Ids
     * @param funcId    功能id
     * @param dateTime 当前时间（UTC）
     * @return 过期的设备id
     */
    List<Long> selectEffectiveDevice(@Param("carIds") Set<Long> carIds, @Param("funcId") Long funcId, @Param("dateTime") String dateTime);

}
