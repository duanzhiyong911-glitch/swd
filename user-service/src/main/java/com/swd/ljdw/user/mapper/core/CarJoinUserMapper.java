package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.CarJoin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author zcone
 */
@Mapper
public interface CarJoinUserMapper {

    CarJoin getByCarId(@Param("carId") Long carId);

}
