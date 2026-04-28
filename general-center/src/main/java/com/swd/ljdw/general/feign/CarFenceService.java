package com.swd.ljdw.general.feign;

import com.swd.ljdw.general.entity.pojo.CarFence;

import java.util.List;

/**
 * @author zcone
 */
public interface CarFenceService {

    List<CarFence> getByIds(List<Long> carFenceIds);


}
