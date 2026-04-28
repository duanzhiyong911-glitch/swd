package com.swd.ljdw.device.feign;

import java.util.List;

/**
 * @author zcone
 */
public interface CarFenceBoundService {

    /**
     * 批量删除和同步
     * @param carId
     * @param carFenceIds
     */
    void delBatchAndSyn(Long carId,List<Long> carFenceIds);

    /**
     * 根据用户id和车辆id获取围栏id
     * @param userId
     * @param carId
     * @return
     */
    List<Long> getCarFenceIdsByUserIdAndCarId(Long userId, Long carId);

}
