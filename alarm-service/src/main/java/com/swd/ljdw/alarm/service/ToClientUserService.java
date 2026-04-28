package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.po.ToClientUser;

/**
 * @author zcone
 */
public interface ToClientUserService {

    ToClientUser getByUserId(Long userId);

}
