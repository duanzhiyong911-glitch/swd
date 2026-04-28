package com.swd.ljdw.device.mapper.core;



import com.swd.ljdw.device.entity.dto.CarUpgradeDetailDto;
import com.swd.ljdw.device.entity.dto.CarUpgradeDetailVO;
import com.swd.ljdw.device.entity.po.CarUpgradeDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CarUpgradeDetailDao {
    Long insert(@Param("carUpgrade") CarUpgradeDetail carUpgrade);

    List<CarUpgradeDetailVO> select(@Param("carUpgradeDetailDto") CarUpgradeDetailDto carUpgradeDetailDto);

    Integer getTotal(@Param("carUpgradeDetailDto") CarUpgradeDetailDto carUpgradeDetailDto);

}
