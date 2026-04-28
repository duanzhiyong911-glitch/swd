package com.swd.ljdw.multimedia.service;

import com.swd.ljdw.multimedia.entity.pojo.ToClientUser;

/**
 * @author zcone
 */
public interface ClientUserService {

    ToClientUser getByUserId(Long userId);

}
