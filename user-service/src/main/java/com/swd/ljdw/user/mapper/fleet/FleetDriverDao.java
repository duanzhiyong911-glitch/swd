package com.swd.ljdw.user.mapper.fleet;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.user.entity.dto.fleet.DriveGetRequestDto;
import com.swd.ljdw.user.entity.dto.fleet.FleetDriverDto;
import com.swd.ljdw.user.entity.pojo.profit.AccountInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 车队版司机mapper
 *
 * @author huangjd
 * @date 2024/7/9 14:39
 */
@Mapper
public interface FleetDriverDao extends BaseMapper<FleetDriverDto> {
    /**
     * 根据用户id查询司机列表信息
     *
     * @param driveGetRequestDto 司机列表信息对象
     * @return 司机信息列表
     */
    List<FleetDriverDto> selectFleetDriverListInfo(@Param("dto") DriveGetRequestDto driveGetRequestDto);

    int getAllFleetDriverListInfoCount(DriveGetRequestDto driveGetRequestDto);


    /**
     * 插入司机列表信息
     * @param fleetDriverDto 司机列表信息对象
     */
    void insertFleetDriverInfo(FleetDriverDto fleetDriverDto);

    /**
     * 根据id更新司机列表信息
     * @param fleetDriverDto 司机列表信息对象
     */
    void updateFleetDriverInfo(FleetDriverDto fleetDriverDto);


    /**
     * 根据id删除司机信息
     */
    void delFleetDriverInfo(@Param("id") Long id);
}
