package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.function.pack.entity.pojo.phone.ClientExpirePosition;

import java.util.List;

/**
 * @author zcone
 */
public interface ClientExpirePositionService {

    void insert(ClientExpirePosition clientExpirePosition);

    void delete(List<Long> userRelateIds);

}
