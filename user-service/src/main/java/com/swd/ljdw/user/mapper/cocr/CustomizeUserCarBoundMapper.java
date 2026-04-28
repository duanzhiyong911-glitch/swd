package com.swd.ljdw.user.mapper.cocr;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUserCarBound;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUserCarBoundVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 定制用户设备绑定表 Mapper 接口
 *
 * @author : icxx
 * @since 2023-08-22
 * @version 1.0
 */
@Mapper
public interface CustomizeUserCarBoundMapper extends BaseMapper<CustomizeUserCarBound> {
    int deleteBatchIdList(@Param("list") List<String> idList, @Param("carId") Long carId);

    int updateByCarId(@Param("carId") Long carId);

    List<CustomizeUserCarBoundVO> selectListById(@Param("carId") Long carId);

    List<CustomizeUserCarBoundVO> selectListByUserId(@Param("userId") Long userId);

    CustomizeUserCarBoundVO selectByUserIdAndCarId(@Param("userId") Long userId, @Param("carId") Long carId);

}
