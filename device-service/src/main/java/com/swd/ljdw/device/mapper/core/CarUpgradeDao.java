package com.swd.ljdw.device.mapper.core;



import com.swd.ljdw.device.entity.dto.CarUpgradeListDto;
import com.swd.ljdw.device.entity.dto.CarUpgradeVO;
import com.swd.ljdw.device.entity.po.CarUpgrade;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CarUpgradeDao {
    Integer insert(@Param("carUpgrade") CarUpgrade carUpgrade);

    List<CarUpgradeVO> select(@Param("carUpgradeListDto") CarUpgradeListDto carUpgradeListDto);

    Integer getTotal(@Param("carUpgradeListDto") CarUpgradeListDto carUpgradeListDto);

}
