package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.user.entity.dto.DriverDTO;
import com.swd.ljdw.user.entity.pojo.Driver;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Description 司机DAO
 * @Author ZCone
 * @Since 2023/6/20 15:59
 */
@Mapper
public interface DriverDao extends BaseMapper<Driver> {
    Driver getByCardNumber(String cardNumber);
    
    Integer getDriverCount(DriverDTO driverDTO);
    
    List<Driver> getDriverList(DriverDTO driverDTO);
}
