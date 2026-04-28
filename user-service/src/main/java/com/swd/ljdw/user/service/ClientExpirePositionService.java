package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.phone.ClientExpirePosition;

import java.util.List;

/**
 * @author zcone
 */
public interface ClientExpirePositionService {

    void insert(ClientExpirePosition clientExpirePosition);

    void delete(List<Long> userRelateIds);

    ClientExpirePosition getPosition(Long userId, Long targetUserId);

}
