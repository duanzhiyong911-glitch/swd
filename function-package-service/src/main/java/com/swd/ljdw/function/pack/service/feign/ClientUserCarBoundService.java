package com.swd.ljdw.function.pack.service.feign;

import java.util.List;

/**
 * @author zcone
 */
public interface ClientUserCarBoundService {

    List<Long> getCarIdsByUserId(Long userId);

}
