package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.pojo.userCarBound.CarBoundLog;
import com.swd.ljdw.device.entity.pojo.userCarBound.CarBoundLogDTO;
import com.swd.ljdw.device.entity.pojo.userCarBound.CarBoundLogReqDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 设备绑定日志 Mapper 接口
 *
 * @author : icxx
 * @since 2023-09-14
 * @version 1.0
 */
@Mapper
public interface CarBoundLogMapper extends BaseMapper<CarBoundLog> {

    /**
     * 分页查询
     * @param dto
     * @return
     */
    List<CarBoundLogDTO> selectPage(@Param("param") CarBoundLogReqDTO dto);

    /**
     * 查询总数
     * @param dto
     * @return
     */
    Long selectPageCount( @Param("param") CarBoundLogReqDTO dto);
}
