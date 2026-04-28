package com.swd.ljdw.location.feign.service;

import com.swd.ljdw.location.entity.po.ClientUserRelate;

/**
 * @author zcone
 */
public interface ClientUserRelateService {

    ClientUserRelate selectByUserIdAndTargetUserId(Long userId, Long targetUserId);

}
