package com.swd.ljdw.general.feign;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.general.entity.pojo.DriverPunchStaVO;
import com.swd.ljdw.general.entity.pojo.DriverPunchVO;

import java.util.Date;
import java.util.List;

/**
 * @author zcone
 */
public interface DriverPunchService {

    /**
     * 根据设备id查询打卡明细
     * @param carIdList 设备id
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param mapType 地图类型
     * @return DriverPunchVO
     */
    List<DriverPunchVO> punchDetailByCarId(List<Long> carIdList, Date startTime, Date endTime, Integer mapType);

    /**
     * 根据设备id查询打卡汇总
     * @param carIdList 设备id
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param mapType 地图类型
     * @param user 用户
     * @return DriverPunchStaVO
     */
    List<DriverPunchStaVO> punchStaByCarId(List<Long> carIdList, Date startTime, Date endTime, Integer mapType, TokenUser user);

}
